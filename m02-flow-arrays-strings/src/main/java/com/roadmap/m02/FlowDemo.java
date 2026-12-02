package com.roadmap.m02;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

/** C12-C17: decision making, loops, methods, varargs and Java's pass-by-value semantics. */
final class FlowDemo {
    private static final Logger LOG = DemoLog.get(FlowDemo.class);

    private FlowDemo() { }

    static void run() {
        int score = 82;
        String grade;
        if (score >= 90) grade = "A";
        else if (score >= 60) grade = "Pass";
        else grade = "Retry";
        String season = switch (score / 100) { case 0 -> "practice"; default -> "exam"; };
        LOG.info("grade=" + grade + ", mode=" + season);
        int total = 0;
        for (int i = 1; i <= 3; i++) total += i; // C13 for
        for (String item : new String[]{"a", "b"}) total += item.length(); // for-each
        int n = 0;
        while (n < 1) n++; // while
        do { n--; } while (n > 0); // do-while executes at least once
        LOG.info("total=" + total + ", overload=" + describe(total) + "/" + describe("value"));
        LOG.info("varargs sum=" + sum(1, 2, 3));
        int original = 7;
        reassign(original);
        StringBuilder shared = new StringBuilder("before");
        mutate(shared);
        LOG.info("pass-by-value: primitive=" + original + ", shared object=" + shared);
        labelledLoop();
    }

    /** C14: labels let break/continue target an outer loop; prefer small methods to reduce label use. */
    private static void labelledLoop() {
        int seen = 0;
        outer: for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (col == 1) continue;
                if (row == 2) break outer;
                seen++;
            }
        }
        LOG.info("labelled iterations=" + seen);
    }

    /** C15: overloads share a name while parameter lists differ. */
    private static String describe(int value) { return "number " + value; }
    private static String describe(String value) { return "text " + value; }

    /** C16: varargs are received as an array and must be the final parameter. */
    private static int sum(int... values) {
        int result = 0;
        for (int value : values) result += value;
        return result;
    }

    /** C17: Java passes a copy of every argument value, including object references. */
    private static void reassign(int value) { value = 99; }
    private static void mutate(StringBuilder value) { value.append(" + changed"); }
}
