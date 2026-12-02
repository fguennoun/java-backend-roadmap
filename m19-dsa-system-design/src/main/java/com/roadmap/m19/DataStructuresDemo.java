package com.roadmap.m19;

import java.util.*;

/** C213-C215: small own implementations, intentionally optimized for clarity over production use. */
final class DataStructuresDemo {
    private static final java.util.logging.Logger LOG = com.roadmap.common.DemoLog.get(DataStructuresDemo.class);
    private DataStructuresDemo() {}

    /** C213 dynamic array grows geometrically; indexed access is O(1), append amortized O(1). */
    static final class DynamicArray {
        private int[] values = new int[2]; private int size;
        void add(int value) { if (size == values.length) values = Arrays.copyOf(values, values.length * 2); values[size++] = value; }
        int get(int index) { if (index < 0 || index >= size) throw new IndexOutOfBoundsException(index); return values[index]; }
        int size() { return size; }
    }
    /** C213 singly linked list: prepend is O(1), indexed lookup O(n). */
    static final class LinkedIntList {
        private Node head; private int size;
        private static final class Node { final int value; Node next; Node(int value, Node next) { this.value = value; this.next = next; } }
        void addFirst(int value) { head = new Node(value, head); size++; }
        int get(int index) { if (index < 0 || index >= size) throw new IndexOutOfBoundsException(index);
            Node cursor = head; while (index-- > 0) cursor = cursor.next; return cursor.value; }
    }
    /** C213 array-backed LIFO stack. */
    static final class ArrayStack {
        private int[] values = new int[4]; private int size;
        void push(int value) { if (size == values.length) values = Arrays.copyOf(values, size * 2); values[size++] = value; }
        int pop() { if (size == 0) throw new NoSuchElementException("empty stack"); return values[--size]; }
    }
    /** C213 circular-buffer FIFO queue distinguishes full and empty by explicit size. */
    static final class CircularQueue {
        private final int[] values; private int head, size;
        CircularQueue(int capacity) { if (capacity < 1) throw new IllegalArgumentException(); values = new int[capacity]; }
        void offer(int value) { if (size == values.length) throw new IllegalStateException("full"); values[(head + size++) % values.length] = value; }
        int poll() { if (size == 0) throw new NoSuchElementException("empty"); int value = values[head]; head = (head + 1) % values.length; size--; return value; }
    }

    /** C214 separate chaining handles collisions; resizing is omitted to keep the example small. */
    static final class ChainedHashTable<K, V> {
        private static final class Entry<K,V> { final K key; V value; Entry<K,V> next; Entry(K k,V v,Entry<K,V> n){key=k;value=v;next=n;} }
        private final Entry<K,V>[] buckets;
        @SuppressWarnings("unchecked") ChainedHashTable(int capacity) { buckets = (Entry<K,V>[]) new Entry[capacity]; }
        void put(K key, V value) { int i = Math.floorMod(key.hashCode(), buckets.length);
            for (Entry<K,V> e=buckets[i]; e!=null; e=e.next) if (e.key.equals(key)) { e.value=value; return; }
            buckets[i] = new Entry<>(key,value,buckets[i]); }
        V get(K key) { for (Entry<K,V> e=buckets[Math.floorMod(key.hashCode(),buckets.length)]; e!=null; e=e.next)
            if(e.key.equals(key)) return e.value; return null; }
    }
    /** C214 unbalanced BST: operations are O(height); sorted input can degrade to O(n). */
    static final class BinarySearchTree {
        private static final class Node { int value; Node left,right; Node(int value){this.value=value;} }
        private Node root;
        void add(int value) { root = insert(root,value); }
        private Node insert(Node n,int v){ if(n==null)return new Node(v); if(v<n.value)n.left=insert(n.left,v); else if(v>n.value)n.right=insert(n.right,v); return n; }
        boolean contains(int value) { Node n=root; while(n!=null){if(value==n.value)return true;n=value<n.value?n.left:n.right;}return false; }
    }
    /** C214 binary min-heap supports peek O(1), insert/remove O(log n). */
    static final class MinHeap {
        private final List<Integer> a = new ArrayList<>();
        void add(int v){a.add(v);int i=a.size()-1;while(i>0){int p=(i-1)/2;if(a.get(p)<=v)break;a.set(i,a.get(p));i=p;}a.set(i,v);}
        int remove(){if(a.isEmpty())throw new NoSuchElementException();int min=a.get(0),last=a.remove(a.size()-1);
            if(!a.isEmpty()){int i=0;while(2*i+1<a.size()){int c=2*i+1;if(c+1<a.size()&&a.get(c+1)<a.get(c))c++;if(a.get(c)>=last)break;a.set(i,a.get(c));i=c;}a.set(i,last);}return min;}
    }
    /** C215 adjacency-list graph; BFS/DFS operate in O(V+E). */
    static final class Graph {
        private final Map<String,List<String>> edges = new LinkedHashMap<>();
        void addEdge(String from,String to){edges.computeIfAbsent(from,k->new ArrayList<>()).add(to);edges.computeIfAbsent(to,k->new ArrayList<>());}
        List<String> neighbors(String node){return edges.getOrDefault(node,List.of());}
    }
    /** C215 trie stores word endings and supports prefix lookup in O(length). */
    static final class Trie {
        private static final class Node { final Map<Character,Node> children=new HashMap<>(); boolean word; }
        private final Node root=new Node();
        void add(String word){Node n=root;for(char c:word.toCharArray())n=n.children.computeIfAbsent(c,k->new Node());n.word=true;}
        boolean hasPrefix(String prefix){Node n=root;for(char c:prefix.toCharArray()){n=n.children.get(c);if(n==null)return false;}return true;}
        boolean contains(String word){Node n=root;for(char c:word.toCharArray()){n=n.children.get(c);if(n==null)return false;}return n.word;}
    }
    static void run(){
        DynamicArray a=new DynamicArray();a.add(4);a.add(9); LinkedIntList l=new LinkedIntList();l.addFirst(3);
        ArrayStack s=new ArrayStack();s.push(6);CircularQueue q=new CircularQueue(2);q.offer(8);
        ChainedHashTable<String,Integer> h=new ChainedHashTable<>(2);h.put("x",1);BinarySearchTree tree=new BinarySearchTree();tree.add(5);tree.add(2);
        MinHeap heap=new MinHeap();heap.add(7);heap.add(1);Graph g=new Graph();g.addEdge("A","B");Trie trie=new Trie();trie.add("tree");
        LOG.info("C213 structures="+a.get(1)+","+l.get(0)+","+s.pop()+","+q.poll()
                +"; C214="+h.get("x")+","+tree.contains(2)+","+heap.remove()+"; C215="+g.neighbors("A")+","+trie.contains("tree"));
    }
}
