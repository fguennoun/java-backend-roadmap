package com.roadmap.m10;

/** Default provider used by the module declaration and classpath service registry. */
public final class SimpleGreetingService implements GreetingService {
    @Override public String greet(String name) { return "Hello, " + name; }
}
