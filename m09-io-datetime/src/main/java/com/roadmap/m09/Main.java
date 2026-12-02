package com.roadmap.m09;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.regex.Pattern;
import java.util.logging.Logger;

import com.roadmap.common.DemoLog;

/** Runs compact demonstrations of Java I/O, regular expressions, and java.time (C94-C104). */
public class Main {
    private static final Logger LOG = DemoLog.get(Main.class);

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("roadmap-io-");
        try {
            Path text = dir.resolve("notes.txt");
            demonstrateFilesAndStreams(text);
            demonstrateSerialization(dir.resolve("record.bin"));
            demonstrateDates();
        } finally {
            try (var paths = Files.walk(dir)) {
                paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try { Files.deleteIfExists(path); } catch (IOException e) { throw new UncheckedIOException(e); }
                });
            }
        }
    }

    /** C94-C100: bytes are for binary data; readers decode bytes using an explicit charset. */
    private static void demonstrateFilesAndStreams(Path file) throws IOException {
        byte[] binary = {65, 66, 67};
        try (InputStream input = new ByteArrayInputStream(binary)) {
            LOG.info("C94 byte count=" + input.readAllBytes().length);
        }
        String message = "Bonjour, UTF-8: café ☕";
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(message);
            writer.newLine();
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            LOG.info("C95-C96 UTF-8 round-trip=" + message.equals(reader.readLine()));
        }
        byte[] encoded = Files.readAllBytes(file);
        LOG.info("C100 UTF-8 bytes=" + encoded.length + ", path=" + file.getFileName());
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            ByteBuffer buffer = ByteBuffer.allocate((int) channel.size());
            channel.read(buffer);
            buffer.flip();
            LOG.info("C97 channel bytes=" + buffer.remaining());
        }
        // Selectors multiplex selectable network channels; ordinary file channels are not selectable.
        boolean valid = Pattern.compile("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")
                .matcher("dev@example.org").matches();
        LOG.info("C101 email-like input valid=" + valid);
    }

    /** C98-C99: serialization is legacy interoperability, not a safe general persistence format. */
    private static void demonstrateSerialization(Path file) throws IOException, ClassNotFoundException {
        UserRecord original = new UserRecord("Ada", "do-not-serialize");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            UserRecord restored = (UserRecord) in.readObject();
            LOG.info("C98-C99 restored=" + restored.name + ", transient secret=" + restored.secret);
        }
    }

    /** C102-C104: local date-times lack a zone; use an instant for globally unambiguous events. */
    private static void demonstrateDates() {
        LocalDate today = LocalDate.of(2026, 12, 2);
        LocalDateTime meeting = today.atTime(9, 30);
        ZonedDateTime paris = meeting.atZone(ZoneId.of("Europe/Paris"));
        Instant instant = paris.toInstant();
        Duration elapsed = Duration.between(instant, instant.plus(Duration.ofHours(2)));
        Period calendarSpan = Period.between(today, today.plusMonths(1));
        String formatted = paris.format(DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm z"));
        LOG.info("C102-C104 " + formatted + ", instant=" + instant
                + ", duration=" + elapsed.toHours() + "h, period=" + calendarSpan);
        LOG.info("C103 fixed offset is not a substitute for regional DST rules: " + paris.getZone());
    }

    private static final class UserRecord implements Serializable {
        /** C99: stabilize the serialized form identifier deliberately. */
        private static final long serialVersionUID = 1L;
        private final String name;
        /** Transient data is omitted and is not restored automatically. */
        private transient String secret;
        private UserRecord(String name, String secret) { this.name = name; this.secret = secret; }
    }
}
