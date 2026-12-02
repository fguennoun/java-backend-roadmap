package com.roadmap.m14;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

/** Versioned demonstrations for concepts C153-C164. */
public final class FeaturesByVersion {
    private static final Logger LOG = DemoLog.get(FeaturesByVersion.class);
    private FeaturesByVersion() { }

    /** C153-C154: Functional pipelines, java.time, and Optional. */
    public static final class Java8 {
        private Java8() { }
        public static void run() {
            List<String> names = List.of("Ada", "Grace", "Linus");
            String result = names.stream().filter(n -> n.length() > 3).map(String::toUpperCase).findFirst().orElse("none");
            Optional<LocalDate> nextDay = Optional.of(LocalDate.now().plusDays(1));
            LOG.info("C153/C154 stream=" + result + ", date=" + nextDay.orElseThrow());
        }
    }

    /** C155: Module-system milestone and Java 9 collection/stream/interface APIs. */
    public static final class Java9 {
        private Java9() { }
        interface Greeter {
            default String greet(String name) { return format(name); }
            private String format(String name) { return "hello " + name; }
        }
        public static void run() {
            List<Integer> values = List.of(1, 2, 3, 4, 5);
            List<Integer> prefix = values.stream().takeWhile(n -> n < 4).toList();
            Greeter greeter = new Greeter() { };
            LOG.info("C155 immutable List/takeWhile/private interface method: " + prefix + ", " + greeter.greet("Java"));
            // A named Java module declares requires/exports in module-info.java; this Maven demo stays on the classpath.
        }
    }

    /** C156: Local-variable type inference retains static typing. */
    public static final class Java10 {
        private Java10() { }
        public static void run() {
            var message = "inferred as String";
            var count = Stream.of(1, 2, 3).count();
            LOG.info("C156 var: " + message + " (" + count + ")");
        }
    }

    /** C157: Uses the JDK HTTP client against a short-lived in-process server. */
    public static final class Java11 {
        private Java11() { }
        public static void run() throws Exception {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/hello", exchange -> {
                byte[] body = "hello from local server".getBytes(java.nio.charset.StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, body.length);
                try (var out = exchange.getResponseBody()) { out.write(body); }
            });
            server.start();
            try {
                URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/hello");
                var response = HttpClient.newHttpClient().send(HttpRequest.newBuilder(uri).GET().build(), HttpResponse.BodyHandlers.ofString());
                LOG.info("C157 HTTP " + response.statusCode() + ": " + response.body());
            } finally { server.stop(0); }
        }
    }

    /** C158: Switch expressions return values and require exhaustive cases. */
    public static final class Java14 {
        private Java14() { }
        public static void run() {
            int day = 6;
            String kind = switch (day) { case 6, 7 -> "weekend"; case 1, 2, 3, 4, 5 -> "weekday"; default -> "invalid"; };
            LOG.info("C158 switch expression: " + kind);
        }
    }

    /** C159: Text blocks make multiline strings and JSON-like examples readable. */
    public static final class Java15 {
        private Java15() { }
        public static void run() {
            String json = """
                    {"language":"Java", "version":21}
                    """;
            LOG.info("C159 text block: " + json.strip());
        }
    }

    /** C160: Records provide concise data carriers with value-oriented semantics. */
    public static final class Java16 {
        private Java16() { }
        record Point(int x, int y) { }
        public static void run() { LOG.info("C160 record: " + new Point(2, 3)); }
    }

    /** C161: Sealed hierarchies constrain which types may extend a base type. */
    public static final class Java17 {
        private Java17() { }
        sealed interface Shape permits Circle, Rectangle { }
        record Circle(double radius) implements Shape { }
        record Rectangle(double width, double height) implements Shape { }
        public static void run() {
            Shape shape = new Circle(2);
            String description = shape instanceof Circle c ? "circle radius=" + c.radius() : "rectangle";
            LOG.info("C161 sealed shape: " + description);
        }
    }

    /** C162-C163: Virtual threads and record patterns with nested patterns and guards. */
    public static final class Java21 {
        private Java21() { }
        record Author(String name) { }
        record Book(String title, Author author, int pages) { }
        public static void run() throws InterruptedException {
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                var tasks = List.of(executor.submit(() -> "one"), executor.submit(() -> "two"));
                LOG.info("C162 virtual thread tasks: " + tasks.get(0).get() + ", " + tasks.get(1).get());
            } catch (java.util.concurrent.ExecutionException e) { throw new IllegalStateException(e); }
            Book book = new Book("Java", new Author("Ada"), 300);
            String label = switch (book) {
                case Book(String title, Author(String name), int pages) when pages > 100 -> title + " by " + name + " (long)";
                case Book(String title, Author(String name), int pages) -> title + " by " + name;
            };
            LOG.info("C163 nested record pattern and guard: " + label);
        }
    }

    /** C164: Scoped Values are a post-Java-21 feature and cannot be compiled on this project's JDK. */
    public static final class Java25Note {
        private Java25Note() { }
        public static void run() {
            LOG.info("C164 Scoped Values: use immutable, dynamically scoped context; Java 21 demo intentionally omits the later API.");
        }
    }
}
