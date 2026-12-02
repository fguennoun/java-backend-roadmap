package com.roadmap.m03;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

/** C24-C35: a compact set of types illustrating object-oriented design and dispatch. */
final class OopDemo {
    private static final Logger LOG = DemoLog.get(OopDemo.class);

    private OopDemo() { }

    static void run() {
        Animal[] animals = {new Dog("Milo"), new Cat("Luna")};
        for (Animal animal : animals) LOG.info(animal.speak()); // C31-C32 dynamic dispatch
        LOG.info(((Dog) animals[0]).speak("playful"));
        new Counter();
        new Counter();
        LOG.info("static init=" + Counter.description() + ", instances=" + Counter.instances);
        LOG.info(new Car(new Engine("electric")).start()); // C35 composition
        LOG.info("interface default=" + new PrintableCard().format());
    }

    /** C24, C28-C30, C33: class state is encapsulated; protected inheritance supports specialization. */
    private abstract static class Animal {
        private final String name;
        protected Animal(String name) { this.name = name; }
        protected final String name() { return name; }
        public abstract String speak();
    }

    /** C25-C26, C30-C32: constructor chaining uses this(), and super initializes the parent. */
    private static final class Dog extends Animal {
        Dog(String name) { this(name, "woof"); }
        private Dog(String name, String sound) { super(name); this.sound = sound; }
        private final String sound;
        @Override public String speak() { return name() + " says " + sound; }
        public String speak(String mood) { return name() + " is " + mood; } // overload
    }

    private static final class Cat extends Animal {
        Cat(String name) { super(name); }
        @Override public String speak() { return name() + " says meow"; }
    }

    /** C27: static fields and blocks belong to the class and run during class initialization. */
    private static final class Counter {
        static final String description;
        static int instances;
        static { description = "class initialized once"; }
        Counter() { instances++; }
        static String description() { return description; }
    }

    /** C34: interfaces define capabilities; a default method provides a reusable implementation. */
    private interface Printable {
        default String format() { return "[card]"; }
    }
    private static final class PrintableCard implements Printable { }

    /** C35: a car delegates engine work to a composed part instead of inheriting engine behavior. */
    private static final class Engine {
        private final String type;
        Engine(String type) { this.type = type; }
        String ignite() { return type + " engine on"; }
    }
    private static final class Car {
        private final Engine engine;
        Car(Engine engine) { this.engine = engine; }
        String start() { return engine.ignite(); }
    }
}
