package com.roadmap.m04;

import com.roadmap.common.DemoLog;
import java.util.List;
import java.util.Objects;
import java.util.logging.Logger;

/** C36-C46: value semantics, nested types and modern Java type modeling. */
final class ObjectFeaturesDemo {
    private static final Logger LOG = DemoLog.get(ObjectFeaturesDemo.class);

    private ObjectFeaturesDemo() { }

    static void run() {
        equalityAndRepresentation();
        copyingAndImmutability();
        nestedAndLocalTypes();
        modernTypesAndPatterns();
    }

    /** C36-C37: equal objects need equal hash codes; toString is diagnostic, getClass is exact runtime type. */
    private static void equalityAndRepresentation() {
        Book a = new Book("Java", "Ada");
        Book b = new Book("Java", "Ada");
        LOG.info("equal/hash=" + a.equals(b) + "/" + (a.hashCode() == b.hashCode()));
        LOG.info(a + " runtime=" + a.getClass().getSimpleName());
    }

    /** C38-C39: shallow copy shares nested state; deep copy duplicates it; immutability needs defensive copies. */
    private static void copyingAndImmutability() {
        MutableProfile original = new MutableProfile(new Address("Paris"));
        MutableProfile shallow = original.shallowCopy();
        MutableProfile deep = original.deepCopy();
        original.address.city = "Lyon";
        LOG.info("shallow/deep=" + shallow.address.city + "/" + deep.address.city);
        ImmutableSettings settings = new ImmutableSettings(List.of("safe", "stable"));
        LOG.info("immutable settings=" + settings.tags());
    }

    /** C40-C41: nested classes express ownership; local and anonymous classes can capture effectively-final values. */
    private static void nestedAndLocalTypes() {
        LOG.info("nested=" + Nested.label() + ", inner=" + new Outer("owned").new Inner().value());
        String prefix = "local";
        class LocalFormatter { String format(String input) { return prefix + ":" + input; } }
        Runnable anonymous = new Runnable() {
            @Override public void run() { LOG.info("anonymous callback executed"); }
        };
        LOG.info(new LocalFormatter().format("class"));
        anonymous.run();
    }

    /** C42-C46: enums, records, sealed hierarchies and pattern matching model closed sets succinctly. */
    private static void modernTypesAndPatterns() {
        LOG.info("enum=" + Priority.HIGH.label() + ", record=" + new Point(2, 4));
        Shape shape = new Circle(3);
        if (shape instanceof Circle circle) { // C45: pattern variable is scoped to the successful branch.
            LOG.info("instanceof area=" + area(circle));
        }
        Shape rectangle = new Rectangle(3, 5);
        LOG.info("switch areas=" + area(shape) + ", " + area(rectangle)); // C46
    }

    private static double area(Shape shape) {
        return switch (shape) {
            case Circle circle -> Math.PI * circle.radius() * circle.radius();
            case Rectangle rectangle -> rectangle.width() * rectangle.height();
        };
    }

    private static final class Book {
        private final String title;
        private final String author;
        Book(String title, String author) { this.title = title; this.author = author; }
        @Override public boolean equals(Object other) {
            return this == other || other instanceof Book book
                    && title.equals(book.title) && author.equals(book.author);
        }
        @Override public int hashCode() { return Objects.hash(title, author); }
        @Override public String toString() { return "Book[" + title + " by " + author + "]"; }
    }

    private static final class Address {
        private String city;
        Address(String city) { this.city = city; }
        Address copy() { return new Address(city); }
    }
    private static final class MutableProfile {
        private final Address address;
        MutableProfile(Address address) { this.address = address; }
        MutableProfile shallowCopy() { return new MutableProfile(address); }
        MutableProfile deepCopy() { return new MutableProfile(address.copy()); }
    }

    private static final class ImmutableSettings {
        private final List<String> tags;
        ImmutableSettings(List<String> tags) { this.tags = List.copyOf(tags); }
        List<String> tags() { return tags; }
    }

    private static final class Nested {
        static String label() { return "static nested"; }
    }
    private static final class Outer {
        private final String state;
        Outer(String state) { this.state = state; }
        private final class Inner { String value() { return state; } }
    }

    private enum Priority {
        LOW("low"), HIGH("high");
        private final String label;
        Priority(String label) { this.label = label; }
        String label() { return label; }
    }
    private record Point(int x, int y) { }

    private sealed interface Shape permits Circle, Rectangle { }
    private record Circle(double radius) implements Shape { }
    private record Rectangle(double width, double height) implements Shape { }
}
