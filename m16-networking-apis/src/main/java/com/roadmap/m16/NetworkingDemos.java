package com.roadmap.m16;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import javax.net.ssl.SSLContext;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/** C177-C188: Small, bounded networking demonstrations using only JDK APIs. */
public final class NetworkingDemos {
    private static final Logger LOG = DemoLog.get(NetworkingDemos.class);
    private NetworkingDemos() { }
    private static final Charset UTF8 = StandardCharsets.UTF_8;

    /** C177: Resolves loopback and exchanges one UDP datagram; UDP preserves messages, not delivery guarantees. */
    public static final class TcpUdpDemo {
        private TcpUdpDemo() { }
        public static void run() throws Exception {
            LOG.info("C177 localhost resolves to " + InetAddress.getByName("localhost").getHostAddress());
            try (DatagramSocket server = new DatagramSocket(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0))) {
                Thread worker = new Thread(() -> {
                    try {
                        byte[] bytes = new byte[128]; DatagramPacket request = new DatagramPacket(bytes, bytes.length);
                        server.receive(request);
                        byte[] reply = ("echo:" + new String(request.getData(), request.getOffset(), request.getLength(), UTF8)).getBytes(UTF8);
                        server.send(new DatagramPacket(reply, reply.length, request.getSocketAddress()));
                    } catch (IOException e) { if (!server.isClosed()) throw new UncheckedIOException(e); }
                });
                worker.start();
                try (DatagramSocket client = new DatagramSocket()) {
                    client.setSoTimeout(2000);
                    byte[] data = "udp".getBytes(UTF8);
                    client.send(new DatagramPacket(data, data.length, InetAddress.getLoopbackAddress(), server.getLocalPort()));
                    byte[] response = new byte[128]; DatagramPacket reply = new DatagramPacket(response, response.length);
                    client.receive(reply); LOG.info("C177 UDP " + new String(reply.getData(), 0, reply.getLength(), UTF8));
                }
                worker.join(2000);
            }
        }
    }

    /** C178: A blocking ServerSocket accepts one loopback client and echoes one line. */
    public static final class SocketDemo {
        private SocketDemo() { }
        public static void run() throws Exception {
            try (ServerSocket server = new ServerSocket()) {
                server.bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0));
                Thread worker = new Thread(() -> {
                    try (Socket socket = server.accept(); var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF8));
                         var out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), UTF8), true)) { out.println("echo:" + in.readLine()); }
                    catch (IOException e) { if (!server.isClosed()) throw new UncheckedIOException(e); }
                });
                worker.start();
                try (Socket client = new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort());
                     var out = new PrintWriter(new OutputStreamWriter(client.getOutputStream(), UTF8), true);
                     var in = new BufferedReader(new InputStreamReader(client.getInputStream(), UTF8))) {
                    client.setSoTimeout(2000); out.println("tcp"); LOG.info("C178 TCP " + in.readLine());
                }
                worker.join(2000);
            }
        }
    }

    /** C179: Uses non-blocking ServerSocketChannel and Selector, while a client sends one small payload. */
    public static final class SelectorDemo {
        private SelectorDemo() { }
        public static void run() throws Exception {
            AtomicReference<Throwable> failure = new AtomicReference<>();
            try (Selector selector = Selector.open(); ServerSocketChannel server = ServerSocketChannel.open()) {
                server.configureBlocking(false); server.bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0));
                int port = ((InetSocketAddress) server.getLocalAddress()).getPort();
                server.register(selector, SelectionKey.OP_ACCEPT);
                Thread worker = new Thread(() -> {
                    try {
                        boolean finished = false;
                        while (!finished && selector.isOpen()) {
                            selector.select(2000);
                            var iterator = selector.selectedKeys().iterator();
                            while (iterator.hasNext()) {
                                SelectionKey key = iterator.next(); iterator.remove();
                                if (key.isAcceptable()) {
                                    SocketChannel channel = server.accept(); channel.configureBlocking(false); channel.register(selector, SelectionKey.OP_READ);
                                } else if (key.isReadable()) {
                                    SocketChannel channel = (SocketChannel) key.channel(); ByteBuffer buffer = ByteBuffer.allocate(256);
                                    int read = channel.read(buffer);
                                    if (read < 0) { channel.close(); finished = true; }
                                    else if (read > 0) { buffer.flip(); while (buffer.hasRemaining()) channel.write(buffer); finished = true; channel.close(); }
                                }
                            }
                        }
                    } catch (Throwable t) { failure.set(t); }
                });
                worker.start();
                try (SocketChannel client = SocketChannel.open(new InetSocketAddress(InetAddress.getLoopbackAddress(), port))) {
                    client.configureBlocking(true); client.socket().setSoTimeout(2000);
                    client.write(ByteBuffer.wrap("nio".getBytes(UTF8)));
                    ByteBuffer response = ByteBuffer.allocate(32); client.read(response); response.flip();
                    LOG.info("C179 Selector echo: " + UTF8.decode(response));
                }
                worker.join(2500);
                if (failure.get() != null) throw new IllegalStateException("Selector server failed", failure.get());
            }
        }
    }

    /** C180: Summarizes common HTTP methods/status codes and their intended semantics. */
    public static final class HttpStatusDemo {
        private HttpStatusDemo() { }
        public static void run() {
            LOG.info("C180 HTTP: GET/200 read; POST/201 create; PUT/200 replace; DELETE/204 remove; 400 bad request; 404 absent; 429 rate limited");
        }
    }

    /** C182: Reports TLS capabilities without connecting to an external host. */
    public static final class TlsDemo {
        private TlsDemo() { }
        public static void run() throws Exception {
            SSLContext context = SSLContext.getDefault();
            LOG.info("C182 default TLS protocols=" + Arrays.toString(context.getSupportedSSLParameters().getProtocols()));
            LOG.info("C182 supported cipher suites=" + context.getSupportedSSLParameters().getCipherSuites().length + " (trust/cert configuration still required)");
        }
    }

    /** C187: Minimal JSON string writer with correct escaping for control characters and quotes. */
    public static final class JsonDemo {
        private JsonDemo() { }
        static String quote(String value) {
            StringBuilder result = new StringBuilder("\"");
            for (char c : value.toCharArray()) {
                switch (c) {
                    case '"' -> result.append("\\\"");
                    case '\\' -> result.append("\\\\");
                    case '\n' -> result.append("\\n");
                    case '\r' -> result.append("\\r");
                    case '\t' -> result.append("\\t");
                    default -> { if (c < 0x20) result.append(String.format("\\u%04x", (int) c)); else result.append(c); }
                }
            }
            return result.append('"').toString();
        }
        public static void run() { LOG.info("C187 escaped JSON string: " + quote("say \"hi\"\n")); }
    }

    /** C181, C183-C186: Cookies, local HttpClient, REST, idempotency, versioning and pagination/rate limiting. */
    public static final class HttpApiDemo {
        private HttpApiDemo() { }
        private static final Map<String, String> SESSIONS = new ConcurrentHashMap<>();
        private static final Map<Integer, String> BOOKS = new ConcurrentHashMap<>();
        private static final Map<String, String> IDEMPOTENT = new ConcurrentHashMap<>();
        private static final AtomicReference<Integer> NEXT_ID = new AtomicReference<>(1);
        private static final TokenBucket LIMITER = new TokenBucket(2, 0.1);

        public static void run() throws Exception {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/session", HttpApiDemo::session);
            server.createContext("/books", HttpApiDemo::books);
            server.createContext("/v1", exchange -> { exchange.getResponseHeaders().set("X-API-Version", "1"); books(exchange); });
            server.createContext("/items", HttpApiDemo::items);
            ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
            server.setExecutor(executor); server.start();
            try {
                HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
                URI root = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
                HttpResponse<String> first = client.send(HttpRequest.newBuilder(root.resolve("/session")).GET().build(), HttpResponse.BodyHandlers.ofString());
                String cookie = first.headers().firstValue("Set-Cookie").orElse("").split(";", 2)[0];
                HttpResponse<String> second = client.send(HttpRequest.newBuilder(root.resolve("/session")).header("Cookie", cookie).GET().build(), HttpResponse.BodyHandlers.ofString());
                LOG.info("C181 session cookie roundtrip: " + first.statusCode() + "/" + second.statusCode());

                HttpRequest create = HttpRequest.newBuilder(root.resolve("/books")).header("Idempotency-Key", "demo-1")
                        .POST(HttpRequest.BodyPublishers.ofString("Distributed Systems")).build();
                HttpResponse<String> created = client.send(create, HttpResponse.BodyHandlers.ofString());
                HttpResponse<String> repeated = client.send(create, HttpResponse.BodyHandlers.ofString());
                HttpResponse<String> uriVersion = client.send(HttpRequest.newBuilder(root.resolve("/v1/books")).GET().build(), HttpResponse.BodyHandlers.ofString());
                HttpResponse<String> headerVersion = client.send(HttpRequest.newBuilder(root.resolve("/books"))
                        .header("Accept", "application/vnd.roadmap.v1+json").GET().build(), HttpResponse.BodyHandlers.ofString());
                LOG.info("C184/185 POST=" + created.statusCode() + " Location=" + created.headers().firstValue("Location").orElse("missing")
                        + "; repeated key returns " + repeated.statusCode() + "; URI/header versions=" +
                        uriVersion.headers().firstValue("X-API-Version").orElse("?") + "/" + headerVersion.headers().firstValue("X-API-Version").orElse("?"));
                HttpRequest update = HttpRequest.newBuilder(root.resolve("/books/1")).PUT(HttpRequest.BodyPublishers.ofString("Updated title")).build();
                LOG.info("C184 PUT=" + client.send(update, HttpResponse.BodyHandlers.ofString()).statusCode());
                HttpRequest page = HttpRequest.newBuilder(root.resolve("/items?page=1&size=2")).GET().build();
                HttpResponse<String> pageResponse = client.send(page, HttpResponse.BodyHandlers.ofString());
                LOG.info("C186 page=" + pageResponse.body() + " Link=" + pageResponse.headers().firstValue("Link").orElse("none"));
                HttpResponse<String> limited = client.send(page, HttpResponse.BodyHandlers.ofString());
                HttpResponse<String> throttled = client.send(page, HttpResponse.BodyHandlers.ofString());
                LOG.info("C186 token bucket statuses=" + pageResponse.statusCode() + "," + limited.statusCode() + "," + throttled.statusCode());
                HttpRequest asyncRequest = HttpRequest.newBuilder(root.resolve("/books")).GET().build();
                LOG.info("C183 async GET=" + client.sendAsync(asyncRequest, HttpResponse.BodyHandlers.ofString()).join().statusCode());
                HttpRequest delete = HttpRequest.newBuilder(root.resolve("/books/1")).DELETE().build();
                LOG.info("C184 DELETE=" + client.send(delete, HttpResponse.BodyHandlers.ofString()).statusCode());
            } finally { server.stop(0); executor.close(); }
        }

        private static void session(HttpExchange exchange) throws IOException {
            String cookie = exchange.getRequestHeaders().getFirst("Cookie");
            String id = cookie == null ? null : Arrays.stream(cookie.split(";")).map(String::trim).filter(v -> v.startsWith("SESSION=")).map(v -> v.substring(8)).findFirst().orElse(null);
            if (id == null || !SESSIONS.containsKey(id)) {
                id = UUID.randomUUID().toString(); SESSIONS.put(id, "active");
                exchange.getResponseHeaders().add("Set-Cookie", "SESSION=" + id + "; Path=/; HttpOnly; SameSite=Strict");
            }
            send(exchange, 200, "session active");
        }

        private static void books(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod(); String path = exchange.getRequestURI().getPath();
            String prefix = path.startsWith("/v1") ? "/v1/books" : "/books";
            if (path.startsWith("/v1") || Optional.ofNullable(exchange.getRequestHeaders().getFirst("Accept"))
                    .orElse("").contains("vnd.roadmap.v1")) exchange.getResponseHeaders().set("X-API-Version", "1");
            if ("GET".equals(method) && (path.equals(prefix) || path.equals("/books"))) {
                String body = BOOKS.entrySet().stream().map(entry -> "{\"id\":" + entry.getKey() + ",\"title\":" + JsonDemo.quote(entry.getValue()) + "}")
                        .collect(java.util.stream.Collectors.joining(",", "[", "]"));
                send(exchange, 200, body); return;
            }
            if ("POST".equals(method) && path.equals(prefix)) {
                String key = exchange.getRequestHeaders().getFirst("Idempotency-Key");
                String body = new String(exchange.getRequestBody().readAllBytes(), UTF8);
                String prior = key == null ? null : IDEMPOTENT.get(key);
                if (prior != null) { exchange.getResponseHeaders().set("Idempotent-Replay", "true"); send(exchange, 200, prior); return; }
                int id = NEXT_ID.getAndUpdate(value -> value + 1); BOOKS.put(id, body);
                String response = "{\"id\":" + id + ",\"title\":" + JsonDemo.quote(body) + "}";
                if (key != null) IDEMPOTENT.put(key, response);
                exchange.getResponseHeaders().set("Location", "/books/" + id); send(exchange, 201, response); return;
            }
            if (path.matches("/books/\\d+")) {
                int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                if ("PUT".equals(method)) { if (!BOOKS.containsKey(id)) { send(exchange, 404, "not found"); return; }
                    BOOKS.put(id, new String(exchange.getRequestBody().readAllBytes(), UTF8)); send(exchange, 200, "updated"); return; }
                if ("DELETE".equals(method)) { if (BOOKS.remove(id) == null) { send(exchange, 404, "not found"); return; }
                    send(exchange, 204, ""); return; }
            }
            send(exchange, 405, "method not allowed");
        }

        private static void items(HttpExchange exchange) throws IOException {
            if (!LIMITER.take()) { exchange.getResponseHeaders().set("Retry-After", "1"); send(exchange, 429, "rate limited"); return; }
            Map<String, String> query = new HashMap<>();
            String raw = exchange.getRequestURI().getRawQuery();
            if (raw != null) for (String part : raw.split("&")) { String[] pair = part.split("=", 2); query.put(pair[0], pair.length == 2 ? pair[1] : ""); }
            int page = Math.max(1, Integer.parseInt(query.getOrDefault("page", "1")));
            int size = Math.max(1, Math.min(20, Integer.parseInt(query.getOrDefault("size", "2"))));
            String body = "{\"page\":" + page + ",\"size\":" + size + ",\"items\":[\"item-" + ((page - 1) * size + 1) + "\"]}";
            exchange.getResponseHeaders().set("Link", "</items?page=" + (page + 1) + "&size=" + size + ">; rel=next"); send(exchange, 200, body);
        }

        private static void send(HttpExchange exchange, int status, String body) throws IOException {
            if (status == 204) { exchange.sendResponseHeaders(status, -1); exchange.close(); return; }
            byte[] bytes = body.getBytes(UTF8);
            if (!body.isEmpty()) exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) { out.write(bytes); }
        }

        private static final class TokenBucket {
            private final int capacity; private final double tokensPerNano;
            private double tokens; private long last = System.nanoTime();
            TokenBucket(int capacity, double tokensPerSecond) { this.capacity = capacity; tokens = capacity; tokensPerNano = tokensPerSecond / 1_000_000_000d; }
            synchronized boolean take() {
                long now = System.nanoTime(); tokens = Math.min(capacity, tokens + (now - last) * tokensPerNano); last = now;
                if (tokens < 1) return false; tokens--; return true;
            }
        }
    }

    /** C188: JDK WebSocket API exists; gRPC usually uses an external HTTP/2 and Protobuf stack. */
    public static final class WebSocketGrpcNote {
        private WebSocketGrpcNote() { }
        public static void run() {
            LOG.info("C188 java.net.http.WebSocket provides async listener callbacks; gRPC is typically generated Protobuf over HTTP/2 (no network demo).");
        }
    }
}
