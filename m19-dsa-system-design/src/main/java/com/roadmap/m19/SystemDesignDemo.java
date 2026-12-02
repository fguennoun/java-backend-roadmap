package com.roadmap.m19;

import java.util.*;
import java.util.function.*;

/** C220-C224 miniature system-design building blocks; real deployments need distributed coordination. */
final class SystemDesignDemo {
    private static final java.util.logging.Logger LOG = com.roadmap.common.DemoLog.get(SystemDesignDemo.class);
    private SystemDesignDemo() {}

    /** C220 round-robin balances requests without considering load. */
    static final class RoundRobin {
        private final List<String> nodes; private int next;
        RoundRobin(List<String> nodes){if(nodes.isEmpty())throw new IllegalArgumentException();this.nodes=List.copyOf(nodes);}
        String next(){String result=nodes.get(next);next=(next+1)%nodes.size();return result;}
    }
    /** C220 least-connections selects the lowest current count, stable tie-breaking by list order. */
    static String leastConnections(Map<String,Integer> active){return active.entrySet().stream().min(Map.Entry.comparingByValue()).orElseThrow().getKey();}
    /** C220 consistent hash ring: virtual nodes reduce key remapping when a node is added. */
    static final class HashRing {
        private final NavigableMap<Integer,String> ring=new TreeMap<>();
        void add(String node,int replicas){for(int i=0;i<replicas;i++)ring.put(hash(node+"#"+i),node);}
        String owner(String key){if(ring.isEmpty())throw new IllegalStateException("empty ring");int h=hash(key);var entry=ring.ceilingEntry(h);return (entry==null?ring.firstEntry():entry).getValue();}
        private int hash(String value){return value.hashCode();} // Production systems use a stable, well-distributed hash.
    }

    /** C221 access-order map is a concise LRU; eviction occurs on insertion beyond capacity. */
    static final class MapLru<K,V> extends LinkedHashMap<K,V> {
        private final int capacity; MapLru(int capacity){super(capacity,0.75f,true);if(capacity<1)throw new IllegalArgumentException();this.capacity=capacity;}
        protected boolean removeEldestEntry(Map.Entry<K,V> eldest){return size()>capacity;}
    }
    /** C221 own LRU: HashMap lookup plus doubly linked recency list, both O(1). */
    static final class Lru<K,V> {
        private final int capacity; private final Map<K,Node<K,V>> map=new HashMap<>(); private final Node<K,V> head=new Node<>(null,null),tail=new Node<>(null,null);
        private static final class Node<K,V>{K k;V v;Node<K,V> p,n;Node(K k,V v){this.k=k;this.v=v;}}
        Lru(int capacity){if(capacity<1)throw new IllegalArgumentException();this.capacity=capacity;head.n=tail;tail.p=head;}
        V get(K key){Node<K,V>x=map.get(key);if(x==null)return null;unlink(x);front(x);return x.v;}
        void put(K key,V value){Node<K,V>x=map.get(key);if(x!=null){x.v=value;unlink(x);}else{x=new Node<>(key,value);map.put(key,x);}front(x);if(map.size()>capacity){Node<K,V>old=tail.p;unlink(old);map.remove(old.k);}}
        private void unlink(Node<K,V>x){x.p.n=x.n;x.n.p=x.p;} private void front(Node<K,V>x){x.n=head.n;x.p=head;head.n.p=x;head.n=x;}
    }
    /** C221 TTL cache uses an injected clock so expiration tests are deterministic. */
    static final class TtlCache<K,V> {
        private record Entry<V>(V value,long expiresAt){} private final Map<K,Entry<V>> data=new HashMap<>();private final LongSupplier clock;
        TtlCache(LongSupplier clock){this.clock=clock;}
        void put(K k,V v,long ttlMillis){data.put(k,new Entry<>(v,clock.getAsLong()+ttlMillis));}
        V get(K k){Entry<V>e=data.get(k);if(e==null)return null;if(clock.getAsLong()>=e.expiresAt()){data.remove(k);return null;}return e.value();}
    }
    /** C222 topic broker demonstrates consumer-group offset/ack semantics and at-least-once redelivery. */
    static final class Broker {
        private final Map<String,List<String>> topics=new HashMap<>();
        void publish(String topic,String message){topics.computeIfAbsent(topic,k->new ArrayList<>()).add(message);}
        Group group(String topic){return new Group(topics.computeIfAbsent(topic,k->new ArrayList<>()));}
        static final class Group {
            private final List<String> messages;private int cursor;private String unacked;
            Group(List<String> messages){this.messages=messages;}
            String poll(){if(unacked!=null)return unacked;if(cursor>=messages.size())return null;return unacked=messages.get(cursor);}
            void acknowledge(){if(unacked==null)throw new IllegalStateException("nothing delivered");cursor++;unacked=null;}
        }
    }

    /** C224 retry uses capped exponential backoff and jitter; injected delay keeps demo/tests fast. */
    static <T> T retry(Supplier<T> operation,int maxAttempts,long baseMillis,DoubleSupplier random,LongConsumer delay){
        if(maxAttempts<1||baseMillis<0)throw new IllegalArgumentException("attempts must be positive and delay non-negative");
        RuntimeException last=null;for(int attempt=0;attempt<maxAttempts;attempt++){try{return operation.get();}catch(RuntimeException e){last=e;if(attempt+1<maxAttempts){long cap=baseMillis*(1L<<Math.min(attempt,20));long jitter=(long)(cap*(0.5+random.getAsDouble()*0.5));delay.accept(jitter);}}}throw last;
    }
    /** C224 circuit breaker has explicit states; clock injection makes timeout transitions testable. */
    static final class CircuitBreaker {
        enum State{CLOSED,OPEN,HALF_OPEN}
        private final int threshold;private final long resetMillis;private final LongSupplier clock;private State state=State.CLOSED;private int failures;private long openedAt;
        CircuitBreaker(int threshold,long resetMillis,LongSupplier clock){this.threshold=threshold;this.resetMillis=resetMillis;this.clock=clock;}
        State state(){if(state==State.OPEN&&clock.getAsLong()-openedAt>=resetMillis)state=State.HALF_OPEN;return state;}
        <T>T execute(Supplier<T> action){State current=state();if(current==State.OPEN)throw new IllegalStateException("circuit open");
            try{T value=action.get();failures=0;if(current==State.HALF_OPEN)state=State.CLOSED;return value;}
            catch(RuntimeException e){if(current==State.HALF_OPEN||++failures>=threshold){state=State.OPEN;openedAt=clock.getAsLong();}throw e;}}
    }

    static void run(){
        RoundRobin rr=new RoundRobin(List.of("n1","n2"));HashRing ring=new HashRing();ring.add("n1",20);ring.add("n2",20);
        MapLru<String,Integer> linked=new MapLru<>(2);linked.put("a",1);Lru<String,Integer> own=new Lru<>(2);own.put("a",1);
        long[] time={0};TtlCache<String,String> ttl=new TtlCache<>(()->time[0]);ttl.put("k","v",5);time[0]=6;
        Broker broker=new Broker();broker.publish("orders","o1");Broker.Group group=broker.group("orders");String delivery=group.poll();
        boolean redelivered=delivery.equals(group.poll());group.acknowledge();
        int[] calls={0};int result=retry(()->{if(++calls[0]<2)throw new IllegalStateException("transient");return 42;},3,10,()->0.5,ms->{});
        CircuitBreaker cb=new CircuitBreaker(1,10,()->time[0]);try{cb.execute(()->{throw new IllegalStateException();});}catch(IllegalStateException ignored){}time[0]+=10;
        LOG.info("C220 RR="+rr.next()+", least="+leastConnections(Map.of("n1",2,"n2",1))+", hash="+ring.owner("user")
                +"; C221 LRU="+linked.size()+"/"+own.get("a")+", expired="+(ttl.get("k")==null)
                +"; C222 ack="+delivery+", redelivery="+redelivered+"; C224 retry="+result+", breaker="+cb.state());
    }
}
