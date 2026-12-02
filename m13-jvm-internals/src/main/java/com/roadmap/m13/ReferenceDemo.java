package com.roadmap.m13;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import java.lang.ref.PhantomReference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.SoftReference;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** C150: Contrasts strong, soft, weak and phantom reachability. */
public final class ReferenceDemo {
    private static final Logger LOG = DemoLog.get(ReferenceDemo.class);
    private ReferenceDemo() { }
    public static void run() {
        Object strong = new Object();
        SoftReference<Object> soft = new SoftReference<>(new Object());
        WeakReference<Object> weak = new WeakReference<>(new Object());
        ReferenceQueue<Object> queue = new ReferenceQueue<>();
        PhantomReference<Object> phantom = new PhantomReference<>(new Object(), queue);
        WeakHashMap<Object, String> cache = new WeakHashMap<>();
        cache.put(new Object(), "temporary key");
        LOG.info("C150 strong=" + (strong != null) + " soft-present=" + (soft.get() != null)
                + " weak-present=" + (weak.get() != null) + " phantom-get=" + phantom.get()
                + " weak-map-size-before-GC=" + cache.size() + " phantom-enqueued-now=" + (queue.poll() != null));
        // GC timing is nondeterministic; never assert that any reference clears immediately.
    }
}
