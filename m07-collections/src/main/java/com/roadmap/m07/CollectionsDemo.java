package com.roadmap.m07;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

import com.roadmap.common.DemoLog;

/** Demonstrates standard collection types, ordering, and iterator semantics. */
public final class CollectionsDemo {
    private static final Logger LOG = DemoLog.get(CollectionsDemo.class);

    private CollectionsDemo() { }

    public static void run() {
        LOG.info("-- Collections --");
        List<String> array = new ArrayList<>(List.of("B", "C"));
        array.add(0, "A");
        LinkedList<String> linked = new LinkedList<>(array);
        linked.addFirst("start");
        LOG.info("C70: ArrayList index=" + array.get(1) + "; LinkedList ends=" + linked.getFirst());

        LOG.info("C71: sets=" + new HashSet<>(List.of("b", "a", "b")) + " / "
                + new LinkedHashSet<>(List.of("b", "a", "b")) + " / "
                + new TreeSet<>(List.of("b", "a", "b")));
        Queue<Integer> queue = new LinkedList<>();
        queue.offer(2); queue.offer(1);
        Queue<Integer> priority = new PriorityQueue<>(queue);
        LOG.info("C72: FIFO=" + queue.poll() + "; priority head=" + priority.peek());
        DequeDemo.run();

        Map<String, Integer> hash = new HashMap<>();
        hash.put("pear", 2); hash.put("apple", 4);
        Map<String, Integer> insertion = new LinkedHashMap<>(hash);
        Map<String, Integer> sorted = new TreeMap<>(hash);
        LOG.info("C73: map sizes=" + hash.size() + "; sorted keys=" + sorted.keySet()
                + "; linked keys=" + insertion.keySet());

        Comparator<String> byLengthThenName = Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder());
        List<String> sortedByComparator = new ArrayList<>(List.of("pear", "fig", "plum"));
        sortedByComparator.sort(byLengthThenName);
        LOG.info("C76: natural=" + new TreeSet<>(List.of("z", "a"))
                + "; comparator sort=" + sortedByComparator);
        ListIterator<String> listIterator = array.listIterator(); // C77
        if (listIterator.hasNext()) listIterator.next();
        if (listIterator.hasPrevious()) LOG.info("C77: reverse step=" + listIterator.previous());
        Iterator<String> iterator = array.iterator();
        try {
            iterator.next();
            array.add("structural change");
            iterator.next(); // C78: fail-fast is best-effort, not synchronization.
        } catch (java.util.ConcurrentModificationException expected) {
            LOG.info("C78: fail-fast iterator detected structural mutation");
        }
        CopyOnWriteArrayList<String> copyOnWrite = new CopyOnWriteArrayList<>(List.of("old"));
        Iterator<String> snapshot = copyOnWrite.iterator();
        copyOnWrite.add("new");
        LOG.info("C78: copy-on-write snapshot=" + snapshot.next() + ", current=" + copyOnWrite);
        Map<String, Integer> concurrent = new ConcurrentHashMap<>();
        concurrent.put("one", 1);
        Iterator<String> weak = concurrent.keySet().iterator();
        concurrent.put("two", 2);
        while (weak.hasNext()) weak.next(); // C78: weakly consistent; no fail-fast guarantee.
        LOG.info("C78: ConcurrentHashMap iterator tolerated concurrent-style update");

        List<String> fixed = List.of("fixed");
        List<String> source = new ArrayList<>(List.of("before"));
        List<String> view = Collections.unmodifiableList(source);
        source.add("after");
        LOG.info("C79: immutable=" + fixed + "; unmodifiable view reflects source=" + view);

        java.util.SequencedCollection<String> sequence = new ArrayList<>(List.of("first", "middle", "last"));
        LOG.info("C80: ends=" + sequence.getFirst() + "," + sequence.getLast()
                + "; reversed=" + sequence.reversed());
        LOG.info("C81: see README complexity table; no timing-based benchmark is meaningful here.");
    }

    /** C72: A deque supports both stack and queue operations at either end. */
    private static final class DequeDemo {
        private static void run() {
            java.util.Deque<String> deque = new java.util.ArrayDeque<>();
            deque.push("stack-top");
            deque.offerLast("queue-tail");
            LOG.info("C72: Deque pop=" + deque.pop() + "; tail=" + deque.removeLast());
        }
    }
}
