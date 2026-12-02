package com.roadmap.m05;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

/** Demonstrates automatic resource closure and suppressed exceptions. */
public final class ResourceDemo {
    private static final Logger LOG = DemoLog.get(ResourceDemo.class);

    private ResourceDemo() { }

    public static void run() {
        LOG.info("-- Resources --");
        try (FailingResource resource = new FailingResource()) { // C52
            resource.use();
        } catch (Exception primary) {
            LOG.info("C52: primary=" + primary.getMessage());
            for (Throwable suppressed : primary.getSuppressed()) { // C55
                LOG.info("C55: suppressed=" + suppressed.getMessage());
            }
        }
    }

    private static final class FailingResource implements AutoCloseable {
        void use() throws Exception { throw new Exception("operation failed"); }
        @Override public void close() throws Exception { throw new Exception("close failed"); }
    }
}
