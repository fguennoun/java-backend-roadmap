package com.roadmap.m15;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcConceptsTest {
    @Test void demonstratesH2AndHashSharding() throws Exception {
        JdbcConcepts.ConnectionDemo.run();
        assertTrue(JdbcConcepts.ShardingDemo.shardFor("customer-42", 4) >= 0);
    }
}
