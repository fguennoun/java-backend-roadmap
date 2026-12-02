package com.roadmap.common;

import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Tiny helper giving every demo a {@link java.util.logging.Logger} with compact console output
 * ("message" for INFO, "[LEVEL] message" otherwise) instead of raw {@code System.out.println}.
 *
 * <p>Usage: {@code private static final Logger LOG = DemoLog.get(MyDemo.class);}
 */
public final class DemoLog {

    private static final Object LOCK = new Object();
    private static boolean configured;

    private DemoLog() {
    }

    /** Returns a logger for the given class, configuring the root logger on first use. */
    public static Logger get(Class<?> type) {
        configure();
        return Logger.getLogger(type.getName());
    }

    private static void configure() {
        synchronized (LOCK) {
            if (configured) {
                return;
            }
            Logger root = Logger.getLogger("");
            for (Handler handler : root.getHandlers()) {
                root.removeHandler(handler);
            }
            root.addHandler(new ConsoleHandler());
            root.setLevel(Level.INFO);
            configured = true;
        }
    }

    /** Writes to the current {@code System.out} so output stays ordered and testable. */
    private static final class ConsoleHandler extends Handler {
        private final Formatter formatter = new Formatter() {
            @Override
            public String format(LogRecord record) {
                String message = formatMessage(record);
                return record.getLevel() == Level.INFO ? message : "[" + record.getLevel() + "] " + message;
            }
        };

        ConsoleHandler() {
            setLevel(Level.ALL);
        }

        @Override
        public void publish(LogRecord record) {
            if (isLoggable(record)) {
                System.out.println(formatter.format(record));
            }
        }

        @Override
        public void flush() {
            System.out.flush();
        }

        @Override
        public void close() {
            flush();
        }
    }
}
