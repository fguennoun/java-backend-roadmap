package com.roadmap.m13;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

/** C146: Warms a deterministic hot method; inspect compilation with -XX:+PrintCompilation. */
public final class JitWarmupDemo {
    private static final Logger LOG = DemoLog.get(JitWarmupDemo.class);
    private JitWarmupDemo() { }
    public static void run() {
        long checksum = 0;
        for (int i = 0; i < 200_000; i++) checksum += hot(i);
        LOG.info("C146 warm-up checksum: " + checksum + " (JIT/code cache are implementation details)");
    }
    private static int hot(int value) { return (value * 31) ^ (value >>> 2); }
}
