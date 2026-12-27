package dev.vexffa;

import java.util.ArrayDeque;

public final class Clicks {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();

    public static void add(int button) {
        if (button == 0) LEFT.add(System.currentTimeMillis());
        if (button == 1) RIGHT.add(System.currentTimeMillis());
    }
    public static int left() { return count(LEFT); }
    public static int right() { return count(RIGHT); }

    private static int count(ArrayDeque<Long> q) {
        long cutoff = System.currentTimeMillis() - 1000;
        while (!q.isEmpty() && q.peek() < cutoff) q.poll();
        return q.size();
    }
}
