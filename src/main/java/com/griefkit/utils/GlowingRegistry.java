/*
 * Decompiled with CFR 0.152.
 */
package com.griefkit.utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class GlowingRegistry {
    private static final Map<Integer, Integer> GLOWING_IDS = new ConcurrentHashMap<Integer, Integer>();
    private static final int DEFAULT_COLOR = -1;

    private GlowingRegistry() {
    }

    public static void add(int entityId, int argbColor) {
        if ((argbColor & 0xFF000000) == 0) {
            argbColor |= 0xFF000000;
        }
        GLOWING_IDS.put(entityId, argbColor);
    }

    public static void add(int entityId) {
        GLOWING_IDS.put(entityId, -1);
    }

    public static void remove(int entityId) {
        GLOWING_IDS.remove(entityId);
    }

    public static void clear() {
        GLOWING_IDS.clear();
    }

    public static boolean isGlowing(int entityId) {
        return GLOWING_IDS.containsKey(entityId);
    }

    public static boolean isEmpty() {
        return GLOWING_IDS.isEmpty();
    }

    public static int getColor(int entityId) {
        return GLOWING_IDS.getOrDefault(entityId, -1);
    }

    public static int getRgbColor(int entityId) {
        return GlowingRegistry.getColor(entityId) & 0xFFFFFF;
    }
}

