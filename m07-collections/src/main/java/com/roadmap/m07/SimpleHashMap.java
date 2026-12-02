package com.roadmap.m07;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import com.roadmap.common.DemoLog;

/** Small pedagogical hash table with chaining and resizing; not a production map. */
public final class SimpleHashMap<K, V> {
    private static final Logger LOG = DemoLog.get(SimpleHashMap.class);
    private static final int DEFAULT_CAPACITY = 4;
    private static final double LOAD_FACTOR = 0.75;
    private List<Entry<K, V>>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public SimpleHashMap() {
        buckets = (List<Entry<K, V>>[]) new List<?>[DEFAULT_CAPACITY];
    }

    /** C74/C75: Spread hash bits, choose a bucket, update or append, then resize if needed. */
    public V put(K key, V value) {
        int index = index(key, buckets.length);
        List<Entry<K, V>> bucket = buckets[index];
        if (bucket == null) buckets[index] = bucket = new ArrayList<>();
        for (Entry<K, V> entry : bucket) {
            if (java.util.Objects.equals(entry.key, key)) {
                V previous = entry.value;
                entry.value = value;
                return previous;
            }
        }
        bucket.add(new Entry<>(key, value));
        size++;
        if (size > buckets.length * LOAD_FACTOR) resize();
        return null;
    }

    /** Returns the value associated with key, or null when absent. */
    public V get(K key) {
        List<Entry<K, V>> bucket = buckets[index(key, buckets.length)];
        if (bucket != null) for (Entry<K, V> entry : bucket)
            if (java.util.Objects.equals(entry.key, key)) return entry.value;
        return null;
    }

    public int size() { return size; }
    public int capacity() { return buckets.length; }

    private static int index(Object key, int capacity) {
        int hash = key == null ? 0 : key.hashCode();
        int spread = hash ^ (hash >>> 16); // C74: fold high hash bits into low bits.
        return spread & (capacity - 1); // Capacity is kept as a power of two.
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        List<Entry<K, V>>[] old = buckets;
        buckets = (List<Entry<K, V>>[]) new List<?>[old.length * 2];
        for (List<Entry<K, V>> bucket : old) {
            if (bucket != null) for (Entry<K, V> entry : bucket) {
                int next = index(entry.key, buckets.length);
                if (buckets[next] == null) buckets[next] = new ArrayList<>();
                buckets[next].add(entry);
            }
        }
    }

    private static final class Entry<K, V> {
        final K key;
        V value;
        Entry(K key, V value) { this.key = key; this.value = value; }
    }

    /** C74/C75: Collision and growth demonstration. */
    public static void runDemo() {
        LOG.info("-- Simplified HashMap --");
        SimpleHashMap<CollisionKey, String> map = new SimpleHashMap<>();
        int initial = map.capacity();
        for (int i = 0; i < 8; i++) map.put(new CollisionKey(i), "v" + i);
        LOG.info("C74: collision lookup=" + map.get(new CollisionKey(3))
                + "; bucket collisions handled by chains");
        LOG.info("C75: capacity " + initial + " -> " + map.capacity()
                + " at load factor " + LOAD_FACTOR);
        // Unlike the JDK HashMap, this teaching version deliberately does not treeify long buckets.
    }

    private record CollisionKey(int id) {
        @Override public int hashCode() { return 1; }
    }
}
