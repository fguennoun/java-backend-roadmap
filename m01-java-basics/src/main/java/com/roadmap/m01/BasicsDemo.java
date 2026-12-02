package com.roadmap.m01;

import com.roadmap.common.DemoLog;
import com.roadmap.m01.model.Greeting;
import java.util.logging.Logger;

/** C1-C10: demonstrates Java runtime, syntax, types, scope, conversions and operators. */
final class BasicsDemo {
    private static final Logger LOG = DemoLog.get(BasicsDemo.class);

    private BasicsDemo() { }

    static void run() {
        runtimeAndEntryPoint();
        primitiveAndReferenceTypes();
        variablesAndConversions();
        wrappersAndOperators();
        LOG.info(new Greeting("Java basics").text());
    }

    /** C1-C3: the JDK provides tools, the JVM executes bytecode, and main is an entry point. */
    private static void runtimeAndEntryPoint() {
        // The JDK includes development tools, while the JRE conceptually groups the runtime and JVM.
        // javac compiles .java to bytecode (.class); the JVM loads and executes that bytecode.
        String classResource = Main.class.getResource("Main.class").toString();
        LOG.info("JVM class resource: " + classResource);
    }

    /** C4-C5: primitives hold values; references identify objects or arrays. */
    private static void primitiveAndReferenceTypes() {
        byte tiny = 1;
        short small = 2;
        int count = 3;
        long large = 4L;
        float decimal = 1.5f;
        double ratio = 2.5;
        char initial = 'J';
        boolean active = true;
        String[] labels = {"primitive", "reference"};
        LOG.info(String.format("primitives=%d/%d/%d/%d/%.1f/%.1f/%s/%s; reference=%s",
                tiny, small, count, large, decimal, ratio, initial, active, labels[0]));
    }

    /** C6-C8: scope limits visibility, final prevents reassignment, and var infers a local type. */
    private static void variablesAndConversions() {
        final int baseline = 10;
        int widened = baseline; // C7: widening conversion is implicit.
        double promoted = widened + 0.75; // int is promoted to double.
        int narrowed = (int) promoted; // Explicit narrowing discards the fractional part.
        var inferred = "local variable type is still String";
        {
            int blockScoped = 1;
            LOG.info("block-local=" + blockScoped);
        }
        LOG.info(inferred + "; narrowed=" + narrowed);
    }

    /** C9-C10: wrappers enable object APIs; operators follow precedence rules. */
    private static void wrappersAndOperators() {
        Integer cachedA = 127;
        Integer cachedB = 127;
        Integer outsideCacheA = 1000;
        Integer outsideCacheB = 1000;
        // Pitfall: never use == to compare wrapper values; cache behavior is not a value contract.
        LOG.info("wrapper == cache/outside: " + (cachedA == cachedB) + "/" + (outsideCacheA == outsideCacheB));
        int sum = 2 + 3 * 4;
        LOG.info("2 + 3 * 4 = " + sum + "; unboxed=" + (Integer.valueOf(4) + 1));
    }
}
