package com.roadmap.m13;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import java.lang.management.ManagementFactory;

/** C152: Captures a small programmatic thread dump with ThreadMXBean. */
public final class ThreadDiagnosticsDemo {
    private static final Logger LOG = DemoLog.get(ThreadDiagnosticsDemo.class);
    private ThreadDiagnosticsDemo() { }
    public static void run() {
        var bean = ManagementFactory.getThreadMXBean();
        var threads = bean.dumpAllThreads(false, false);
        LOG.info("C152 ThreadMXBean thread dump: " + threads.length + " threads; sample=" +
                (threads.length == 0 ? "none" : threads[0].getThreadName()));
    }
}
