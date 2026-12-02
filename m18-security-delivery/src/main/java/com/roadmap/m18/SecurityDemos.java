package com.roadmap.m18;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Set;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.atomic.AtomicInteger;


/** Executable security lessons; production systems should use reviewed frameworks and key management. */
public final class SecurityDemos {
    private static final Logger LOG = DemoLog.get(SecurityDemos.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private SecurityDemos() {}

    /** C201: validate allow-listed input, escape HTML output and confine paths to a root. */
    static void validation() {
        String role = allowListed("reader", Set.of("reader", "editor"));
        String html = escapeHtml("<script>alert('x')</script>");
        Path root = Path.of("/srv/uploads").toAbsolutePath().normalize();
        Path safe = confinedPath(root, "report.txt");
        try { confinedPath(root, "..\\..\\etc\\passwd"); throw new AssertionError("traversal accepted"); }
        catch (IllegalArgumentException expected) { LOG.info("C201 traversal rejected"); }
        // SQL: NEVER concatenate input; use PreparedStatement("... WHERE name = ?") and bind the value.
        String unsafe = "SELECT * FROM users WHERE name = '" + "' OR '1'='1" + "'";
        LOG.info("C201 allow-list=" + role + ", escaped=" + html + ", path=" + safe.getFileName()
                + ", unsafe-SQL-example=" + unsafe.contains("OR"));
    }
    static String allowListed(String value, Set<String> allowed) {
        if (!allowed.contains(value)) throw new IllegalArgumentException("value not allowed");
        return value;
    }
    static String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#x27;");
    }
    static Path confinedPath(Path root, String untrusted) {
        Path normalizedRoot = root.toAbsolutePath().normalize();
        Path candidate = normalizedRoot.resolve(untrusted).normalize();
        if (!candidate.startsWith(normalizedRoot)) throw new IllegalArgumentException("path escapes root");
        return candidate;
    }

    /** C202: authentication identifies the principal; authorization checks a requested capability. */
    static void authorization() {
        record Principal(String user, Set<String> roles) {}
        Principal principal = new Principal("sam", Set.of("READER"));
        boolean mayRead = principal.roles().contains("READER");
        boolean mayDelete = principal.roles().contains("ADMIN");
        LOG.info("C202 authenticated=" + principal.user() + ", read=" + mayRead + ", delete=" + mayDelete);
    }

    /** C203: PBKDF2 password derivation and AES-GCM authenticated encryption, never custom crypto. */
    static void crypto() throws GeneralSecurityException {
        char[] password = "correct horse battery".toCharArray();
        byte[] salt = new byte[16]; RANDOM.nextBytes(salt);
        byte[] verifier = Passwords.derive(password, salt, 120_000);
        boolean accepted = Passwords.verify("correct horse battery".toCharArray(), salt, verifier, 120_000);
        Arrays.fill(password, '\0');
        byte[] keyBytes = new byte[32]; RANDOM.nextBytes(keyBytes);
        SecretKey key = new SecretKeySpec(keyBytes, "AES");
        byte[] nonce = new byte[12]; RANDOM.nextBytes(nonce); // Unique nonce per key; never reuse.
        byte[] encrypted = AesGcm.encrypt(key, nonce, "private payload".getBytes(StandardCharsets.UTF_8));
        String clear = new String(AesGcm.decrypt(key, nonce, encrypted), StandardCharsets.UTF_8);
        LOG.info("C203 PBKDF2 accepted=" + accepted + ", AES-GCM=" + clear);
    }
    static final class Passwords {
        private Passwords() {}
        static byte[] derive(char[] password, byte[] salt, int iterations) throws GeneralSecurityException {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, 256);
            try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
            finally { spec.clearPassword(); }
        }
        static boolean verify(char[] attempt, byte[] salt, byte[] expected, int iterations) throws GeneralSecurityException {
            byte[] actual = derive(attempt, salt, iterations); Arrays.fill(attempt, '\0');
            return MessageDigest.isEqual(expected, actual);
        }
    }
    static final class AesGcm {
        private AesGcm() {}
        static byte[] encrypt(SecretKey key, byte[] nonce, byte[] plaintext) throws GeneralSecurityException {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, nonce));
            return cipher.doFinal(plaintext);
        }
        static byte[] decrypt(SecretKey key, byte[] nonce, byte[] ciphertext) throws GeneralSecurityException {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, nonce));
            return cipher.doFinal(ciphertext); // Authentication failure throws; never return unauthenticated plaintext.
        }
    }

    /** C204: safe correlation context, structured log boundary and tiny monotonic metrics. */
    static void observability() {
        CorrelationContext.withId("req-7", () -> LOG.info("C204 request completed correlation=" + CorrelationContext.current()));
        LongAdder requests = new LongAdder(); long start = System.nanoTime(); requests.increment();
        long elapsedMicros = (System.nanoTime() - start) / 1_000;
        LOG.info("C204 counter=" + requests.sum() + ", elapsed-us=" + elapsedMicros);
    }
    static final class CorrelationContext {
        private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();
        static String current() { return CURRENT.get(); }
        static void withId(String id, Runnable work) {
            CURRENT.set(id); try { work.run(); } finally { CURRENT.remove(); }
        }
    }

    /** C206: business service consumes a port; the fake is a small working substitute in a unit test. */
    static void fake() {
        interface PriceCatalog { int centsFor(String sku); }
        class Checkout {
            private final PriceCatalog catalog; Checkout(PriceCatalog catalog) { this.catalog = catalog; }
            int total(String sku, int quantity) { if (quantity < 1) throw new IllegalArgumentException("quantity");
                return Math.multiplyExact(catalog.centsFor(sku), quantity); }
        }
        PriceCatalog fake = sku -> sku.equals("book") ? 1200 : 0;
        PriceCatalog stub = sku -> 500; // Stub returns a fixed response independent of input.
        AtomicInteger calls = new AtomicInteger();
        PriceCatalog mock = sku -> { calls.incrementAndGet(); return 300; }; // Hand-written interaction mock.
        int fakeTotal = new Checkout(fake).total("book", 2);
        int stubTotal = new Checkout(stub).total("anything", 1);
        new Checkout(mock).total("observed", 1);
        LOG.info("C206 fake=" + fakeTotal + ", stub=" + stubTotal + ", mock calls=" + calls.get());
    }

    /** C212: read deployment configuration from environment with local defaults. */
    static void configuration() {
        String port = System.getenv().getOrDefault("APP_PORT", "8080");
        String region = System.getenv().getOrDefault("APP_REGION", "local");
        LOG.info("C212 config: port=" + port + ", region=" + region);
    }

    public static void runAll() throws GeneralSecurityException {
        validation(); authorization(); crypto(); observability(); fake(); configuration();
    }
}
