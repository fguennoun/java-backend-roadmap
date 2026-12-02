package com.roadmap.m08;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.logging.Logger;

import com.roadmap.common.DemoLog;

/** Demonstrates lambdas, functional composition, and stream operations. */
public final class LambdaStreamDemo {
    private static final Logger LOG = DemoLog.get(LambdaStreamDemo.class);

    private LambdaStreamDemo() { }

    public static void run() {
        LOG.info("-- Lambdas and Streams --");
        Action greet = message -> LOG.info("C82/C83: " + message); // C82, C83
        greet.execute("functional interface");

        Function<String, String> trim = String::trim;
        Function<String, Integer> size = String::length;
        LOG.info("C84: andThen=" + trim.andThen(size).apply("  Java "));
        LOG.info("C84: compose=" + size.compose((Integer n) -> "x".repeat(n)).apply(3));
        Predicate<String> nonEmpty = s -> !s.isEmpty();
        LOG.info("C84: predicate=" + nonEmpty.and(s -> s.length() > 2).test("Java")
                + "; negate=" + nonEmpty.negate().test(""));
        Consumer<String> print = LOG::info;
        print.accept("C84: consumer");
        Supplier<String> supplied = () -> "ready";
        UnaryOperator<Integer> increment = n -> n + 1;
        BinaryOperator<Integer> add = Integer::sum;
        LOG.info("C85: " + supplied.get() + ", " + increment.apply(4) + ", " + add.apply(2, 3));

        Function<String, Integer> staticReference = Integer::parseInt; // C86: static
        Function<String, String> boundReference = "Java"::concat; // C86: bound instance
        Function<String, String> unboundReference = String::toUpperCase; // C86: unbound instance
        Supplier<StringBuilder> constructorReference = StringBuilder::new; // C86: constructor
        LOG.info("C86: " + staticReference.apply("7") + ", " + boundReference.apply(" 21")
                + ", " + unboundReference.apply("streams") + ", " + constructorReference.get());

        int threshold = 3; // C87: effectively final local captured by a lambda.
        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        LOG.info("C87: captured threshold=" + numbers.stream().filter(n -> n > threshold).toList());

        List<String> trace = new ArrayList<>();
        var lazy = numbers.stream().peek(n -> trace.add("peek" + n)).filter(n -> n > 3); // C88: lazy
        LOG.info("C88: before terminal=" + trace.size());
        LOG.info("C88: terminal=" + lazy.toList() + "; after=" + trace);

        int total = numbers.stream().filter(n -> n % 2 == 1).map(n -> n * n)
                .flatMap(n -> java.util.stream.Stream.of(n)).reduce(0, Integer::sum); // C89
        LOG.info("C89: map/filter/flatMap/reduce=" + total);

        List<String> words = List.of("pear", "plum", "apple", "apricot", "kiwi");
        Map<Character, List<String>> grouped = words.stream().collect(Collectors.groupingBy(w -> w.charAt(0)));
        Map<Boolean, List<String>> partitions = words.stream().collect(Collectors.partitioningBy(w -> w.length() > 4));
        String joined = words.stream().collect(Collectors.joining(","));
        Map<String, Integer> lengths = words.stream().collect(Collectors.toMap(w -> w, String::length));
        Map<Character, Long> counts = words.stream().collect(Collectors.groupingBy(w -> w.charAt(0), Collectors.counting()));
        Map<Character, Integer> totalLengths = words.stream().collect(Collectors.groupingBy(
                w -> w.charAt(0), Collectors.summingInt(String::length)));
        LOG.info("C90: groups=" + grouped.keySet() + "; partitions=" + partitions.keySet()
                + "; joined=" + joined + "; toMap=" + lengths.size());
        LOG.info("C90: downstream count=" + counts + "; summed lengths=" + totalLengths);

        var stats = IntStream.rangeClosed(1, 5).summaryStatistics(); // C91: primitive stream
        List<Integer> boxed = IntStream.of(2, 4, 6).boxed().toList();
        LOG.info("C91: stats=" + stats + "; boxed=" + boxed);

        List<Integer> parallelOrdered = numbers.parallelStream().map(n -> n * 2).toList(); // C92
        List<Integer> sideEffects = java.util.Collections.synchronizedList(new ArrayList<>());
        numbers.parallelStream().forEachOrdered(sideEffects::add);
        LOG.info("C92: parallel result=" + parallelOrdered + "; ordered terminal=" + sideEffects);
        // Avoid shared mutable state in parallel pipelines; a synchronized collection adds contention and is not a default fix.

        Optional<String> found = words.stream().filter(w -> w.startsWith("ap")).findFirst(); // C93
        String result = found.map(String::toUpperCase).orElseGet(() -> "NOT FOUND");
        LOG.info("C93: optional=" + result + "; absent=" + Optional.<String>empty().orElse("fallback"));
        // Pitfall: Optional.get() without checking and Optional fields/parameters obscure rather than clarify absence.
    }

    /** C83: A functional interface has exactly one abstract method. */
    @FunctionalInterface
    interface Action { void execute(String message); }
}
