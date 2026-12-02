package com.roadmap.m10;

import java.lang.annotation.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.*;
import java.util.ServiceLoader;
import java.util.logging.Logger;

import com.roadmap.common.DemoLog;

/** Demonstrates annotations, reflection, invocation, modules, and service discovery (C105-C116). */
public class Main {
    private static final Logger LOG = DemoLog.get(Main.class);

    public static void main(String[] args) throws Throwable {
        demonstrateAnnotations();
        demonstrateReflectionAndHandles();
        demonstrateProxy();
        ServiceLoader.load(GreetingService.class).findFirst()
                .ifPresent(service -> LOG.info("C115 service=" + service.greet("Ravi")));
    }

    /** C105-C108: annotations are metadata; annotation processors run during compilation. */
    private static void demonstrateAnnotations() throws ReflectiveOperationException {
        @SuppressWarnings("unused") String intentionallyUnused = "suppression is narrow";
        LOG.info("C105 built-in annotations compile-time checked; deprecated="
                + Main.class.getDeclaredMethod("legacyLabel").isAnnotationPresent(Deprecated.class));
        Method marked = Main.class.getDeclaredMethod("markedDemo");
        DemoTag tag = marked.getAnnotation(DemoTag.class);
        LOG.info("C106-C107 runtime annotation=" + tag.value() + ", target=" + marked.getName());
        marked.invoke(null);
        // C108: javax.annotation.processing.Processor and javax.lang.model.* provide compile-time scanning/code generation.
    }

    /** C109-C110: reflection discovers members; set accessibility only when the module permits it. */
    private static void demonstrateReflectionAndHandles() throws Throwable {
        Method method = Main.class.getMethod("greeting", String.class);
        LOG.info("C109-C110 reflection=" + method.invoke(new Main(), "Mina"));
        MethodHandle handle = MethodHandles.lookup().findVirtual(Main.class, "greeting",
                MethodType.methodType(String.class, String.class));
        LOG.info("C112 method handle=" + (String) handle.invokeExact(new Main(), "Noah"));
    }

    /** C111: a JDK dynamic proxy intercepts interface calls; keep handlers small and explicit. */
    private static void demonstrateProxy() {
        GreetingService proxy = (GreetingService) Proxy.newProxyInstance(
                GreetingService.class.getClassLoader(), new Class<?>[]{GreetingService.class},
                (instance, method, arguments) -> "[proxy] " + method.invoke(new SimpleGreetingService(), arguments));
        LOG.info("C111 proxy=" + proxy.greet("Lin"));
    }

    /** Public method used by reflection and method handles. */
    public String greeting(String name) { return "Hello, " + name; }

    @Deprecated(since = "1.0", forRemoval = false)
    private static String legacyLabel() { return "legacy"; }

    @DemoTag("runtime-retained")
    private static void markedDemo() { LOG.info("C108 scanned one annotated method at runtime"); }

    /** C105: functional-interface annotation lets the compiler enforce the single abstract method contract. */
    @FunctionalInterface
    interface TextAction { void accept(String text); }

    /** C105: @SafeVarargs is valid only on final, static, or constructors because of heap-pollution risks. */
    @SafeVarargs
    private static final <T> int count(T... values) { return values.length; }
}

/** C106-C107: runtime retention makes this metadata available through reflection. */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
@interface DemoTag { String value(); }
