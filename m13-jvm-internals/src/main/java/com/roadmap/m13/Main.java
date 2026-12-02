package com.roadmap.m13;

/** Runs compact demonstrations of JVM internals. */
public class Main {
    public static void main(String[] args) throws Exception {
        ClassLoadingDemo.run();
        MemoryDemo.run();
        StackDemo.run();
        JitWarmupDemo.run();
        ReferenceDemo.run();
        LeakDemo.run();
        ThreadDiagnosticsDemo.run();
    }
}
