package com.griefkit.placement;

import java.util.LinkedList;
import java.util.Queue;

public class PlacementManager {
    private final Queue<Object> queue = new LinkedList<>();

    public void enqueue(Object step) {
        queue.offer(step);
    }

    public Queue<Object> getQueue() {
        return queue;
    }

    public void clear() {
        queue.clear();
    }

    // Wither.java などから呼ばれる、待機中（アイドル）か判定するメソッドを追加
    public boolean isIdle() {
        return queue.isEmpty();
    }
}
