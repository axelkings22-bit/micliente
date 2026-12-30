package com.micliente;

import java.util.ArrayDeque;
import java.util.Deque;

public final class Clicks {
    public static final Deque<Long> LEFT = new ArrayDeque<>();
    public static final Deque<Long> RIGHT = new ArrayDeque<>();

    public static int count(Deque<Long> clicks) {
        long limit = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peekFirst() < limit) clicks.pollFirst();
        return clicks.size();
    }
}
