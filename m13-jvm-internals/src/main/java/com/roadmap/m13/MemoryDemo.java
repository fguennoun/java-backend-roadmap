package com.roadmap.m13;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryPoolMXBean;

/** C143, C145, C147-C149: Inspects heap pools, Metaspace, GC and active collectors. */
public final class MemoryDemo {
    private static final Logger LOG = DemoLog.get(MemoryDemo.class);
    private MemoryDemo() { }
    public static void run() {
        var heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        LOG.info("C143 heap used/max: " + heap.getUsed() + "/" + heap.getMax());
        for (MemoryPoolMXBean pool : ManagementFactory.getMemoryPoolMXBeans()) {
            String name = pool.getName();
            if (name.toLowerCase().contains("meta") || name.toLowerCase().contains("eden") ||
                    name.toLowerCase().contains("survivor") || name.toLowerCase().contains("old"))
                LOG.info("C143/C145 pool: " + name + " used=" + pool.getUsage().getUsed());
        }
        LOG.info("C147 gc request is advisory; counts: " + ManagementFactory.getGarbageCollectorMXBeans()
                .stream().map(gc -> gc.getName() + "=" + gc.getCollectionCount()).toList());
        LOG.info("C148 active collectors: " + ManagementFactory.getGarbageCollectorMXBeans().stream()
                .map(gc -> gc.getName()).toList());
        LOG.info("C149 ZGC/Shenandoah are selectable collectors on supported JDK builds; see README flags.");
    }
}
