package com.roadmap.m12;

import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.logging.Logger;

import com.roadmap.common.DemoLog;

/** Runs bounded examples of advanced concurrency APIs available without preview features (C129-C140). */
public class Main {
    private static final Logger LOG = DemoLog.get(Main.class);

    public static void main(String[] args) throws Exception {
        demonstrateLocksAndMemoryModel();
        demonstrateAtomicsAndExecutors();
        demonstrateForkJoinAndConcurrentCollections();
        demonstrateCoordination();
        demonstrateThreadLocalAndVirtualThreads();
    }

    /** C129-C130: lock release/acquire creates happens-before; optimistic StampedLock reads must validate. */
    private static void demonstrateLocksAndMemoryModel() {
        ReentrantLock lock = new ReentrantLock();
        int[] guarded = {0};
        lock.lock();
        try { guarded[0]++; } finally { lock.unlock(); }
        ReadWriteLock rw = new ReentrantReadWriteLock();
        rw.writeLock().lock();
        try { guarded[0]++; } finally { rw.writeLock().unlock(); }
        int lockedRead;
        rw.readLock().lock();
        try { lockedRead = guarded[0]; } finally { rw.readLock().unlock(); }
        StampedLock stamped = new StampedLock();
        long stamp = stamped.tryOptimisticRead();
        int snapshot = guarded[0];
        if (!stamped.validate(stamp)) {
            stamp = stamped.readLock();
            try { snapshot = guarded[0]; } finally { stamped.unlockRead(stamp); }
        }
        LOG.info("C129-C130 lock-protected snapshot=" + snapshot + ", read lock=" + lockedRead);
    }

    /** C131-C133: atomics provide CAS; executors own worker lifecycle; futures compose asynchronous work. */
    private static void demonstrateAtomicsAndExecutors() throws Exception {
        AtomicInteger atomic = new AtomicInteger();
        LongAdder adder = new LongAdder();
        for (int i = 0; i < 100; i++) { atomic.incrementAndGet(); adder.increment(); }
        AtomicInteger casValue = new AtomicInteger();
        int current;
        do { current = casValue.get(); } while (!casValue.compareAndSet(current, current + 1));
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            Future<Integer> future = pool.submit(() -> 21 * 2);
            CompletableFuture<Integer> composed = CompletableFuture.supplyAsync(() -> 20, pool)
                    .thenApply(value -> value + 22)
                    .exceptionally(error -> -1)
                    .orTimeout(2, TimeUnit.SECONDS);
            LOG.info("C131 atomic=" + atomic.get() + ", LongAdder=" + adder.sum() + ", CAS=" + casValue.get());
            LOG.info("C132-C133 future=" + future.get() + ", composed=" + composed.get());
        }
        CompletableFuture<String> fallback = CompletableFuture.<String>failedFuture(new IllegalStateException("demo"))
                .exceptionally(error -> "recovered");
        LOG.info("C133 exception handling=" + fallback.join());
    }

    /** C134-C135: ForkJoinTask splits recursive work; concurrent collections coordinate shared access. */
    private static void demonstrateForkJoinAndConcurrentCollections() {
        ForkJoinPool pool = new ForkJoinPool(2);
        try { LOG.info("C134 fork-join sum=" + pool.invoke(new SumTask(1, 100))); }
        finally { pool.shutdown(); }
        ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();
        BlockingQueue<String> queue = new LinkedBlockingQueue<>();
        counts.merge("java", 1, Integer::sum);
        queue.add("job");
        LOG.info("C135 map=" + counts + ", queue poll=" + queue.poll());
    }

    /** C136-C137: latches are one-shot, barriers reusable, and permits/phases model different coordination. */
    private static void demonstrateCoordination() throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(2);
        CyclicBarrier barrier = new CyclicBarrier(2);
        Thread a = new Thread(() -> rendezvous(ready, barrier));
        Thread b = new Thread(() -> rendezvous(ready, barrier));
        a.start(); b.start();
        if (!ready.await(2, TimeUnit.SECONDS)) throw new IllegalStateException("workers did not arrive");
        a.join(1000); b.join(1000);
        Semaphore permits = new Semaphore(1);
        Phaser phaser = new Phaser(1);
        phaser.register();
        phaser.arriveAndDeregister();
        int phase = phaser.arriveAndAwaitAdvance();
        try { permits.acquire(); LOG.info("C136-C137 barrier passed; phase=" + phase + ", permits=" + permits.availablePermits()); }
        finally { permits.release(); }
    }

    private static void rendezvous(CountDownLatch ready, CyclicBarrier barrier) {
        ready.countDown();
        try { barrier.await(1, TimeUnit.SECONDS); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        catch (BrokenBarrierException | TimeoutException e) { throw new IllegalStateException(e); }
    }

    /** C138-C140: virtual threads suit blocking workloads; avoid pinning them in long synchronized blocks. */
    private static void demonstrateThreadLocalAndVirtualThreads() throws Exception {
        ThreadLocal<String> requestId = ThreadLocal.withInitial(() -> "unset");
        try (ExecutorService virtuals = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<String> task = virtuals.submit(() -> {
                requestId.set("req-7");
                try { return requestId.get() + " on " + Thread.currentThread(); }
                finally { requestId.remove(); }
            });
            LOG.info("C138-C139 " + task.get(2, TimeUnit.SECONDS));
        }
        Thread.ofVirtual().start(() -> LOG.info("C139 direct virtual task")).join();
        // C138: ScopedValue is preview in Java 21 (finalized in Java 25); its immutable, bounded binding avoids ThreadLocal cleanup.
        // C140: StructuredTaskScope is preview in Java 21/25; use scoped task lifetime/failure propagation when available.
        // This portable equivalent uses invokeAll: all child tasks are joined before leaving their owner scope.
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            List<Future<Integer>> children = pool.invokeAll(List.of(() -> 2, () -> 3));
            LOG.info("C140 invokeAll equivalent=" + (children.get(0).get() + children.get(1).get()));
        }
    }

    private static final class SumTask extends RecursiveTask<Long> {
        private final int start, end;
        private SumTask(int start, int end) { this.start = start; this.end = end; }
        @Override protected Long compute() {
            if (end - start < 16) {
                long sum = 0;
                for (int i = start; i <= end; i++) sum += i;
                return sum;
            }
            int middle = (start + end) / 2;
            SumTask left = new SumTask(start, middle), right = new SumTask(middle + 1, end);
            left.fork();
            return right.compute() + left.join();
        }
    }
}
