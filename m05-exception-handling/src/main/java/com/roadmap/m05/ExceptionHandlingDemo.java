package com.roadmap.m05;

import com.roadmap.common.DemoLog;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.logging.Logger;

/** Demonstrates exception taxonomy, propagation, handling, and diagnostics. */
public final class ExceptionHandlingDemo {
    private static final Logger LOG = DemoLog.get(ExceptionHandlingDemo.class);

    private ExceptionHandlingDemo() { }

    public static void run() {
        LOG.info("-- Exceptions --");
        LOG.info("C47: " + RuntimeException.class.getSuperclass().getSimpleName()
                + " -> " + Exception.class.getSuperclass().getSimpleName()
                + "; Error also extends " + Error.class.getSuperclass().getSimpleName());
        try {
            checkedOperation("ok"); // C48: checked exception must be caught or declared.
            checkedOperation("bad");
        } catch (IOException e) {
            LOG.info("C48: handled checked exception: " + e.getMessage());
        }

        try {
            validate(-1); // C50: throw starts exceptional control flow.
        } catch (IllegalArgumentException e) {
            LOG.info("C49/C50: " + e.getMessage());
        } finally {
            LOG.info("C49: finally runs after the try/catch");
        }

        try {
            parseOrRead("bad");
        } catch (IOException | NumberFormatException e) { // C51: unrelated types only.
            LOG.info("C51: multi-catch: " + e.getClass().getSimpleName());
        }

        try {
            loadRecord(null);
        } catch (RecordException e) {
            LOG.info("C53/C54: " + e.getMessage() + "; cause="
                    + e.getCause().getClass().getSimpleName());
            StringWriter trace = new StringWriter();
            e.printStackTrace(new PrintWriter(trace)); // C57: capture a trace for diagnostics.
            LOG.info("C57: trace contains loadRecord=" + trace.toString().contains("loadRecord"));
        }

        // C58: catch narrowly and add context; do not silently ignore or use exceptions for normal flow.
    }

    private static void checkedOperation(String value) throws IOException {
        if ("bad".equals(value)) throw new IOException("input unavailable");
    }

    private static void validate(int value) {
        if (value < 0) throw new IllegalArgumentException("value must be non-negative");
    }

    private static void parseOrRead(String text) throws IOException {
        if ("io".equals(text)) throw new IOException("read failed");
        Integer.parseInt(text);
    }

    private static void loadRecord(String id) throws RecordException {
        try {
            if (id == null) throw new IllegalStateException("missing record id");
        } catch (IllegalStateException cause) {
            throw new RecordException("could not load record", cause);
        }
    }

    /** C53: Checked exception that retains a lower-level cause (C54). */
    public static final class RecordException extends Exception {
        public RecordException(String message, Throwable cause) { super(message, cause); }
    }
}
