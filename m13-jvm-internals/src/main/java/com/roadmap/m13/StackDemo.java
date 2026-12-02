package com.roadmap.m13;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

/** C144: Shows per-thread frames and safely catches a bounded stack overflow. */
public final class StackDemo {
    private static final Logger LOG = DemoLog.get(StackDemo.class);
    private StackDemo() { }
    public static void run() {
        LOG.info("C144 Java frames sample: " + StackWalker.getInstance().walk(s -> s.limit(3)
                .map(StackWalker.StackFrame::getMethodName).toList()));
        try { recurse(0); }
        catch (StackOverflowError expected) { LOG.info("C144 caught StackOverflowError at depth " + depth); }
        // Each thread has frames and a PC; native calls also use native execution state/stack.
    }
    private static int depth;
    private static void recurse(int value) {
        depth = value;
        recurse(value + 1);
    }
}
