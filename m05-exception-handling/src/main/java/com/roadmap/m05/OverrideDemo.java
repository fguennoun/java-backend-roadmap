package com.roadmap.m05;

import com.roadmap.common.DemoLog;
import java.io.IOException;
import java.util.logging.Logger;

/** Shows the checked-exception rule for overridden methods. */
public final class OverrideDemo {
    private static final Logger LOG = DemoLog.get(OverrideDemo.class);

    private OverrideDemo() { }

    public static void run() {
        LOG.info("-- Overriding --");
        Reader reader = new InMemoryReader();
        try {
            LOG.info("C56: " + reader.read());
        } catch (IOException e) {
            LOG.warning("unexpected: " + e.getMessage());
        }
    }

    interface Reader { String read() throws IOException; }

    static final class InMemoryReader implements Reader {
        // C56: implementation may omit the checked exception, but cannot add a broader one.
        @Override public String read() { return "memory"; }
    }
}
