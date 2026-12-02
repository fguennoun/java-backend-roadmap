package com.roadmap.m11;

import java.lang.management.ManagementFactory;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

import com.roadmap.common.DemoLog;

/** Runs bounded demonstrations of core Java threading concepts (C117-C128). */
public class Main {
    private static final Logger LOG = DemoLog.get(Main.class);

    public static void main(String[] args) throws Exception {
        demonstrateThreadBasics();
        demonstrateCoordinationAndInterrupt();
        demonstrateSynchronizationAndVisibility();
        demonstrateTryLockAndDeadlockDetection();
        demonstrateProducerConsumer();
    }

    /** C117-C120: a process owns resources; threads share process memory. run() is an ordinary call. */
    private static void demonstrateThreadBasics() throws Exception {
        Runnable work = () -> LOG.info("C118 worker=" + Thread.currentThread().getName());
        Thread started = new Thread(work, "started-worker");
        LOG.info("C119 new state=" + started.getState());
        started.start();
        started.join();
        work.run(); // C120 executes on this thread, unlike start(), which schedules a new thread.
        FutureTask<Integer> result = new FutureTask<>((Callable<Integer>) () -> 42);
        new Thread(result, "callable-worker").start();
        LOG.info("C118 callable result=" + result.get());
        Thread daemon = new Thread(() -> { }, "background-daemon");
        daemon.setDaemon(true); // Configure before start; daemon threads do not keep the JVM alive.
        daemon.start();
        daemon.join();
        LOG.info("C122 daemon=" + daemon.isDaemon() + ", terminated=" + started.getState());
    }

    /** C121: interruption is a cooperative cancellation request; restore the flag when propagating. */
    private static void demonstrateCoordinationAndInterrupt() throws InterruptedException {
        Thread sleeper = new Thread(() -> {
            try { Thread.sleep(TimeUnit.SECONDS.toMillis(5)); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }, "interruptible-sleeper");
        sleeper.start();
        sleeper.interrupt();
        sleeper.join(1000);
        LOG.info("C121 interrupted worker terminated=" + !sleeper.isAlive());
    }

    /** C123-C126: intrinsic locks protect invariants; volatile guarantees visibility, not atomic increments. */
    private static void demonstrateSynchronizationAndVisibility() throws InterruptedException {
        UnsafeCounter unsafe = new UnsafeCounter();
        Thread[] racingWorkers = new Thread[4];
        for (int i = 0; i < racingWorkers.length; i++) {
            racingWorkers[i] = new Thread(() -> { for (int n = 0; n < 10_000; n++) unsafe.increment(); });
            racingWorkers[i].start();
        }
        for (Thread worker : racingWorkers) worker.join();
        LOG.info("C126 racy count (not guaranteed)=" + unsafe.value);
        Counter counter = new Counter();
        Thread[] workers = new Thread[4];
        for (int i = 0; i < workers.length; i++) {
            workers[i] = new Thread(() -> { for (int n = 0; n < 10_000; n++) counter.increment(); });
            workers[i].start();
        }
        for (Thread worker : workers) worker.join();
        LOG.info("C123,C126 safe count=" + counter.value());
        StopFlag flag = new StopFlag();
        Thread observer = new Thread(() -> { while (!flag.stop) Thread.onSpinWait(); });
        observer.start();
        Thread.sleep(10);
        flag.stop = true;
        observer.join(1000);
        LOG.info("C125 volatile published stop=" + !observer.isAlive());
    }

    /** C127: use timed tryLock to keep the opposite-order example bounded; production code should order locks. */
    private static void demonstrateTryLockAndDeadlockDetection() throws InterruptedException {
        ReentrantLock first = new ReentrantLock(), second = new ReentrantLock();
        CountDownLatch start = new CountDownLatch(1);
        Thread left = contender(first, second, start, "left");
        Thread right = contender(second, first, start, "right");
        left.start(); right.start(); start.countDown();
        left.join(1000); right.join(1000);
        long[] deadlocked = ManagementFactory.getThreadMXBean().findDeadlockedThreads();
        LOG.info("C127 tryLock workers finished=" + (!left.isAlive() && !right.isAlive())
                + ", detected deadlock=" + (deadlocked != null));
        // Livelock is active retry without progress; starvation is prolonged lack of scheduling/lock access.
    }

    private static Thread contender(ReentrantLock outer, ReentrantLock inner, CountDownLatch start, String name) {
        return new Thread(() -> {
            try {
                start.await();
                if (outer.tryLock(100, TimeUnit.MILLISECONDS)) {
                    try { inner.tryLock(100, TimeUnit.MILLISECONDS); }
                    finally { outer.unlock(); }
                    if (inner.isHeldByCurrentThread()) inner.unlock();
                }
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }, name);
    }

    /** C124,C128: wait/notifyAll must be guarded by a condition loop to handle spurious wakeups. */
    private static void demonstrateProducerConsumer() throws InterruptedException {
        OneSlot slot = new OneSlot();
        Thread consumer = new Thread(() -> {
            try { LOG.info("C128 consumed=" + slot.take()); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        consumer.start();
        slot.put("message");
        consumer.join(1000);
        LOG.info("C124 consumer finished=" + !consumer.isAlive());
    }

    private static final class Counter {
        private int value;
        public synchronized void increment() { value++; }
        public int value() { synchronized (this) { return value; } }
    }
    /** C126 pitfall: this read-modify-write operation is not atomic. */
    private static final class UnsafeCounter {
        private int value;
        void increment() { value++; }
    }
    private static final class StopFlag { private volatile boolean stop; }

    private static final class OneSlot {
        private String value;
        synchronized void put(String item) throws InterruptedException {
            while (value != null) wait();
            value = item;
            notifyAll();
        }
        synchronized String take() throws InterruptedException {
            while (value == null) wait();
            String item = value;
            value = null;
            notifyAll();
            return item;
        }
    }
}
