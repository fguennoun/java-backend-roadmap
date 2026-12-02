package com.roadmap.m02;

import com.roadmap.common.DemoLog;
import java.util.Arrays;
import java.util.logging.Logger;

/** C18-C23: array shapes, utility methods, string identity and text construction. */
final class ArraysStringsDemo {
    private static final Logger LOG = DemoLog.get(ArraysStringsDemo.class);

    private ArraysStringsDemo() { }

    static void run() {
        int[] oneDimensional = {3, 1, 2};
        int[][] rectangular = {{1, 2}, {3, 4}};
        int[][] jagged = {{5}, {6, 7}};
        LOG.info("arrays=" + Arrays.toString(oneDimensional) + ", matrix=" + rectangular[1][1] + ", jagged=" + jagged[1].length);
        Arrays.sort(oneDimensional); // C19: Arrays provides sorting, searching, copying and formatting helpers.
        LOG.info("sorted=" + Arrays.toString(oneDimensional) + ", index=" + Arrays.binarySearch(oneDimensional, 2));
        String first = "roadmap";
        String second = "road" + "map";
        String runtime = new String("roadmap");
        // C20-C21: literals are pooled; String is immutable; == checks identity, equals checks content.
        LOG.info("string identity/content=" + (first == second) + "/" + first.equals(runtime));
        StringBuilder builder = new StringBuilder("Java").append(' ').append(21);
        StringBuffer synchronizedBuffer = new StringBuffer("safe legacy buffer"); // synchronized; usually unnecessary today
        String block = """
                %s: %s
                """.formatted(builder, synchronizedBuffer); // C22-C23
        LOG.info(block.stripTrailing());
        LOG.info("formatted=" + String.format("%02d items", oneDimensional.length));
    }
}
