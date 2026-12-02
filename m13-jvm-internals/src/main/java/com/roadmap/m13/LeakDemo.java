package com.roadmap.m13;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import java.util.ArrayList;
import java.util.List;

/** C151: Models bounded static-cache and listener leaks without exhausting memory. */
public final class LeakDemo {
    private static final Logger LOG = DemoLog.get(LeakDemo.class);
    private static final List<byte[]> RETAINED_CACHE = new ArrayList<>();
    private static final List<Runnable> LISTENERS = new ArrayList<>();
    private LeakDemo() { }
    public static void run() {
        for (int i = 0; i < 8; i++) RETAINED_CACHE.add(new byte[1024]);
        Runnable listener = () -> { };
        LISTENERS.add(listener);
        LOG.info("C151 retained objects in intentionally bounded cache/listeners: " +
                RETAINED_CACHE.size() + "/" + LISTENERS.size());
        LISTENERS.remove(listener); // Unregister listeners when their owner is disposed.
    }
}
