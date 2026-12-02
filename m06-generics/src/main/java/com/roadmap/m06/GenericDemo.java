package com.roadmap.m06;

import com.roadmap.common.DemoLog;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/** Demonstrates generic declarations, variance, and type-erasure constraints. */
public final class GenericDemo {
    private static final Logger LOG = DemoLog.get(GenericDemo.class);

    private GenericDemo() { }

    public static void run() {
        LOG.info("-- Generics --");
        Box<String> box = new Box<>("typed"); // C59
        LOG.info("C59: " + box.get());
        LOG.info("C60: " + first(List.of("alpha", "beta")));
        Transformer<String, Integer> length = String::length;
        LOG.info("C61: generic interface=" + length.transform("types"));
        Measurable item = new Measurable() {
            @Override public double measure() { return 12.5; }
        };
        LOG.info("C61/C62: " + maximum(List.of(item, new Measurable() {
            @Override public double measure() { return 7.0; }
        })).measure());

        List<Integer> source = List.of(3, 5, 8);
        LOG.info("C63: unknown-list size=" + sizeOf(source));
        LOG.info("C63/C64: sum=" + sum(source));
        List<Number> destination = new ArrayList<>();
        copy(source, destination); // C65/C66: producer extends, consumer super.
        LOG.info("C65/C66: copied=" + destination);

        LOG.info("C67: runtime classes equal="
                + (new ArrayList<String>().getClass() == new ArrayList<Integer>().getClass()));
        rawTypePitfall();
        LOG.info("C69: see comments for compile-time generic restrictions");
    }

    /** C59: Generic class stores a value without losing its static type. */
    static final class Box<T> {
        private final T value;
        Box(T value) { this.value = value; }
        T get() { return value; }
    }

    /** C61: Generic interface relates an input type to a distinct output type. */
    interface Transformer<S, T> { T transform(S source); }

    /** Bounded comparable interface used by the maximum example. */
    interface Measurable extends Comparable<Measurable> {
        double measure();
        @Override default int compareTo(Measurable other) {
            return Double.compare(measure(), other.measure());
        }
    }

    /** C60: Method declares its own type parameter and bound (C62). */
    static <T> T first(List<T> values) { return values.get(0); }

    /** C63: An unbounded wildcard can safely describe a collection of unknown values. */
    static int sizeOf(List<?> values) { return values.size(); }

    /** C62: Bounded parameter permits comparison without knowing the concrete type. */
    static <T extends Comparable<? super T>> T maximum(List<T> values) {
        T best = values.get(0);
        for (T value : values) if (value.compareTo(best) > 0) best = value;
        return best;
    }

    /** C63/C64: Read safely from an unknown subtype. */
    static double sum(List<? extends Number> values) {
        double total = 0;
        for (Number value : values) total += value.doubleValue();
        return total;
    }

    /** C65/C66: Write values into a destination capable of holding Integer. */
    static void copy(List<? extends Integer> source, List<? super Integer> destination) {
        for (Integer value : source) destination.add(value);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void rawTypePitfall() {
        List<String> names = new ArrayList<>();
        List raw = names; // C68: raw usage compiles with unchecked warnings.
        raw.add(42);
        Object polluted = names.get(0);
        LOG.info("C68: raw list polluted with " + polluted.getClass().getSimpleName());
        // C69: Java forbids primitive type arguments, new T(), static T fields, and direct new T[...].
        // Use wrapper types, a Supplier<T>/Class<T>, method-level type variables, or Object[] internally.
    }
}
