package com.roadmap.m19;

/** C219 estimates complexity using operation counts, not noisy wall-clock timing. */
final class ComplexityDemo {
    private static final java.util.logging.Logger LOG = com.roadmap.common.DemoLog.get(ComplexityDemo.class);
    private ComplexityDemo() {}
    static long comparisons(int n){long count=0;for(int i=0;i<n;i++)for(int j=0;j<n;j++)count++;return count;}
    static void run(){int n=10;LOG.info("C219 nested-loop operations for n="+n+": "+comparisons(n)+" (quadratic growth)");}
}
