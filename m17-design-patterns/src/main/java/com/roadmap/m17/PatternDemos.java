package com.roadmap.m17;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Compact executable examples for C189-C199. */
public final class PatternDemos {
    private static final Logger LOG = DemoLog.get(PatternDemos.class);
    private PatternDemos() {}

    /** C189 SOLID: comments identify violations; the contracts below show the improved direction. */
    static void solid() {
        // Before S: one class calculates, persists and emails; after: responsibilities are separate.
        interface Discount { int apply(int price); }
        // Before O: edit a switch for every new shape; after: add a new implementation.
        interface Area { double area(); }
        record Circle(double radius) implements Area { public double area() { return Math.PI * radius * radius; } }
        // Before L: a Square subclass of mutable Rectangle breaks setWidth/setHeight expectations.
        interface Bird { String move(); }
        record Sparrow() implements Bird { public String move() { return "fly"; } }
        record Penguin() implements Bird { public String move() { return "swim"; } }
        // Before I: implementers forced to support unrelated print/scan methods; after narrow contracts.
        interface Printable { String print(); }
        interface Scannable { String scan(); }
        // Before D: service constructs FileDatabase directly; after it accepts an abstraction.
        interface Store { String read(); }
        record MemoryStore() implements Store { public String read() { return "memory"; } }
        Discount tenPercent = price -> price * 90 / 100;
        Store store = new MemoryStore();
        LOG.info("C189 SOLID: area=" + new Circle(2).area() + ", discount=" + tenPercent.apply(100)
                + ", bird=" + new Penguin().move() + ", DIP=" + store.read());
    }

    /** C190 DRY/KISS/YAGNI: share stable logic, choose a simple rule, defer unused features. */
    static void principles() {
        // Before DRY: duplicate tax calculation in every checkout; extract one reusable function.
        java.util.function.IntUnaryOperator withTax = amount -> amount + amount / 10;
        // KISS: explicit loop is preferable to a configurable framework for one sum.
        int total = List.of(3, 4).stream().mapToInt(Integer::intValue).sum();
        // YAGNI: do not build unused coupon tiers until a real requirement exists.
        LOG.info("C190 principles: tax=" + withTax.applyAsInt(total));
    }

    /** C191 constructor injection and a hand-written composition root. */
    static void injection() {
        interface Greeting { String text(); }
        class Greeter { private final Greeting greeting; Greeter(Greeting greeting) { this.greeting = greeting; }
            String greet() { return greeting.text(); } }
        // Composition root selects production/test implementation at the application boundary.
        Greeting greeting = () -> "Hello from injected dependency";
        LOG.info("C191 DI: " + new Greeter(greeting).greet());
    }

    /** Initialization-on-demand holder singleton (member class, so it may declare static members). */
    static final class HolderRegistry {
        private HolderRegistry() { }

        private static final class Holder { static final HolderRegistry INSTANCE = new HolderRegistry(); }

        static HolderRegistry instance() { return Holder.INSTANCE; }
    }

    /** C192 enum and holder singletons; avoid racy double-checked locking without volatile. */
    static void singleton() {
        enum EnumRegistry { INSTANCE }
        // Pitfall: double-checked locking on a plain non-volatile field can publish partial state.
        LOG.info("C192 singleton: enum=" + EnumRegistry.INSTANCE + ", holder=" + HolderRegistry.instance());
    }

    /** C193 factory methods and abstract factory create products without exposing construction details. */
    static void factories() {
        interface Button { String paint(); }
        record LightButton() implements Button { public String paint() { return "light button"; } }
        record DarkButton() implements Button { public String paint() { return "dark button"; } }
        class ButtonFactory { Button create(String theme) { return theme.equals("dark") ? new DarkButton() : new LightButton(); } }
        interface WidgetFactory { Button button(); }
        WidgetFactory darkFamily = DarkButton::new;
        LOG.info("C193 factory: " + new ButtonFactory().create("light").paint()
                + "; abstract family=" + darkFamily.button().paint());
    }

    /** C194 builder makes options readable; prototype copies state rather than reconfiguring from scratch. */
    static void creation() {
        record Server(String host, int port, boolean tls) {
            static class Builder {
                private String host = "localhost"; private int port = 8080; private boolean tls;
                Builder host(String value) { host = value; return this; }
                Builder port(int value) { port = value; return this; }
                Builder tls(boolean value) { tls = value; return this; }
                Server build() { if (port < 1 || port > 65535) throw new IllegalArgumentException("port");
                    return new Server(host, port, tls); }
            }
            Server copy() { return new Server(host, port, tls); }
        }
        Server original = new Server.Builder().host("api.example").tls(true).build();
        LOG.info("C194 creation: " + original.copy());
    }

    /** C195 adapter translates a legacy interface; facade coordinates a subsystem. */
    static void structural() {
        interface CelsiusSensor { double celsius(); }
        class LegacyFahrenheit { double readFahrenheit() { return 68; } }
        CelsiusSensor adapter = () -> (new LegacyFahrenheit().readFahrenheit() - 32) * 5 / 9;
        class Facade { String start() { return "authenticate -> connect -> serve"; } }
        LOG.info("C195 structural: " + adapter.celsius() + "C; facade=" + new Facade().start());
    }

    /** C196 decorator adds behavior; proxy controls access while preserving a common interface. */
    static void wrapping() {
        interface Text { String value(); }
        Text plain = () -> "roadmap";
        Text decorated = () -> "[" + plain.value().toUpperCase() + "]";
        class ProtectedResource implements Supplier<String> {
            private final boolean allowed; ProtectedResource(boolean allowed) { this.allowed = allowed; }
            public String get() { if (!allowed) throw new SecurityException("denied"); return "secret"; }
        }
        LOG.info("C196 wrapping: " + decorated.value() + "; proxy=" + new ProtectedResource(true).get());
    }

    /** C197 strategy swaps an algorithm without branching at the caller. */
    static void strategy() {
        interface Shipping { int cost(int weight); }
        Shipping standard = weight -> weight * 2, express = weight -> weight * 5;
        LOG.info("C197 strategy: standard=" + standard.cost(3) + ", express=" + express.cost(3));
    }

    /** C198 observer notifies a snapshot of subscribers to avoid mutation during iteration. */
    static void observer() {
        class Topic {
            private final List<java.util.function.Consumer<String>> listeners = new ArrayList<>();
            void subscribe(java.util.function.Consumer<String> listener) { listeners.add(listener); }
            void publish(String event) { List.copyOf(listeners).forEach(listener -> listener.accept(event)); }
        }
        Topic topic = new Topic(); topic.subscribe(event -> LOG.info("C198 observer: " + event));
        topic.publish("published\n");
    }

    /** C199 command encapsulates an action; template method fixes workflow and delegates a step. */
    static void behavioral() {
        interface Command { String execute(); }
        Command command = () -> "saved";
        abstract class Report { final String render() { return header() + body(); }
            String header() { return "Report: "; } abstract String body(); }
        Report report = new Report() { String body() { return "ready"; } };
        LOG.info("C199 behavioral: command=" + command.execute() + ", template=" + report.render());
    }

    static void runAll() {
        solid(); principles(); injection(); singleton(); factories(); creation(); structural();
        wrapping(); strategy(); observer(); behavioral();
    }
}
