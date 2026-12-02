package com.roadmap.m19;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;

/** Verifies algorithm edge cases and injected-clock resilience transitions. */
class AlgorithmsDemoTest {
    @Test void sortingAndBinarySearchHandleDuplicatesAndEmptyArrays(){
        assertArrayEquals(new int[]{1,2,2,5},AlgorithmsDemo.mergeSort(new int[]{5,2,1,2}));
        int[] input={4,1,3};AlgorithmsDemo.quickSort(input);assertArrayEquals(new int[]{1,3,4},input);
        assertEquals(-1,AlgorithmsDemo.binarySearch(new int[0],8));assertEquals(1,AlgorithmsDemo.binarySearch(new int[]{1,4,9},4));
    }
    @Test void backtrackingAndDynamicProgramming(){
        assertEquals(2,AlgorithmsDemo.nQueens(4));assertEquals(2,AlgorithmsDemo.permutations("ab").size());
        assertTrue(AlgorithmsDemo.subsetSum(new int[]{2,3,7},10));assertFalse(AlgorithmsDemo.subsetSum(new int[]{1,2},8));
        assertEquals(9,AlgorithmsDemo.knapsack(new int[]{2,3,4},new int[]{4,5,7},5));
        assertEquals(3,AlgorithmsDemo.lcs("abcde","ace"));assertEquals(55,AlgorithmsDemo.fibonacci(10));
    }
    @Test void retryAndCircuitBreakerAreDeterministic(){
        int[] attempts={0};assertEquals("ok",SystemDesignDemo.retry(()->{if(++attempts[0]<3)throw new IllegalArgumentException();return "ok";},3,2,()->0.5,ms->assertTrue(ms>0)));
        AtomicLong clock=new AtomicLong();var breaker=new SystemDesignDemo.CircuitBreaker(1,5,clock::get);
        assertThrows(IllegalStateException.class,()->breaker.execute(()->{throw new IllegalStateException("down");}));
        assertEquals(SystemDesignDemo.CircuitBreaker.State.OPEN,breaker.state());clock.set(5);
        assertEquals("up",breaker.execute(()->"up"));assertEquals(SystemDesignDemo.CircuitBreaker.State.CLOSED,breaker.state());
    }
    @Test void ttlAndLruEvictExpectedEntries(){
        var cache=new SystemDesignDemo.Lru<String,Integer>(1);cache.put("a",1);cache.put("b",2);assertNull(cache.get("a"));
        long[] time={0};var ttl=new SystemDesignDemo.TtlCache<String,String>(()->time[0]);ttl.put("x","y",3);time[0]=3;assertNull(ttl.get("x"));
    }
}
