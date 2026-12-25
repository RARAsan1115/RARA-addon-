// SPDX-License-Identifier: GPL-3.0-or-later

package com.griefkit.utils;

import net.minecraft.util.math.BlockPos;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Reflective Baritone integration used by the KekNuker port (Musheor's
 * musheor.utils.internal.PathingHelper / BaritoneHelper). Keeping it reflective means
 * the addon builds and runs with or without a Baritone build installed.
 */
public final class KekPathingHelper {
    private static boolean tried;
    private static boolean available;
    private static Object pathingBehavior;
    private static Object customGoalProcess;
    private static Object selectionManager;
    private static Method isPathingMethod;
    private static Method hasPathMethod;
    private static Method cancelEverythingMethod;
    private static Method setGoalAndPathMethod;
    private static Method goalMinMethod;
    private static Method goalMaxMethod;
    private static Method getSelectionsMethod;
    private static Constructor<?> goalNearConstructor;

    private KekPathingHelper() {}

    private static synchronized void ensureInit() {
        if (tried) return;
        tried = true;

        var loader = net.fabricmc.loader.api.FabricLoader.getInstance();
        if (!(loader.isModLoaded("baritone") || loader.isModLoaded("baritone-meteor") || loader.isModLoaded("baritone-api"))) {
            return;
        }
        try {
            Class<?> apiClass = Class.forName("baritone.api.BaritoneAPI");
            Object provider = apiClass.getMethod("getProvider").invoke(null);
            Object primary = provider.getClass().getMethod("getPrimaryBaritone").invoke(provider);
            if (primary == null) return;

            pathingBehavior = primary.getClass().getMethod("getPathingBehavior").invoke(primary);
            customGoalProcess = primary.getClass().getMethod("getCustomGoalProcess").invoke(primary);
            selectionManager = primary.getClass().getMethod("getSelectionManager").invoke(primary);

            isPathingMethod = pathingBehavior.getClass().getMethod("isPathing");
            hasPathMethod = pathingBehavior.getClass().getMethod("hasPath");
            cancelEverythingMethod = pathingBehavior.getClass().getMethod("cancelEverything");

            Class<?> goalClass = Class.forName("baritone.api.pathing.goals.Goal");
            setGoalAndPathMethod = customGoalProcess.getClass().getMethod("setGoalAndPath", goalClass);
            goalNearConstructor = Class.forName("baritone.api.pathing.goals.GoalNear").getConstructor(BlockPos.class, int.class);

            getSelectionsMethod = selectionManager.getClass().getMethod("getSelections");
            Class<?> selectionClass = Class.forName("baritone.api.selection.ISelection");
            goalMinMethod = selectionClass.getMethod("min");
            goalMaxMethod = selectionClass.getMethod("max");

            available = true;
        } catch (Throwable ignored) {
            available = false;
        }
    }

    public static boolean isAvailable() {
        ensureInit();
        return available;
    }

    public static boolean isPathing() {
        ensureInit();
        if (!available) return false;
        try {
            return (boolean) isPathingMethod.invoke(pathingBehavior);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean hasGoal() {
        ensureInit();
        if (!available) return false;
        try {
            return (boolean) hasPathMethod.invoke(pathingBehavior);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void cancel() {
        ensureInit();
        if (!available) return;
        try {
            cancelEverythingMethod.invoke(pathingBehavior);
        } catch (Throwable ignored) {}
    }

    public static void pathNear(BlockPos pos, int range) {
        ensureInit();
        if (!available || pos == null) return;
        try {
            Object goal = goalNearConstructor.newInstance(pos, range);
            setGoalAndPathMethod.invoke(customGoalProcess, goal);
        } catch (Throwable ignored) {}
    }

    /** Every Baritone selection as a {min, max} pair; empty without Baritone or without selections. */
    public static List<BlockPos[]> getSelections() {
        ensureInit();
        List<BlockPos[]> result = new ArrayList<>();
        if (!available) return result;
        try {
            Object raw = getSelectionsMethod.invoke(selectionManager);
            if (raw == null) return result;
            int length = java.lang.reflect.Array.getLength(raw);
            for (int i = 0; i < length; i++) {
                Object selection = java.lang.reflect.Array.get(raw, i);
                if (selection == null) continue;
                BlockPos min = (BlockPos) goalMinMethod.invoke(selection);
                BlockPos max = (BlockPos) goalMaxMethod.invoke(selection);
                if (min != null && max != null) result.add(new BlockPos[]{min, max});
            }
        } catch (Throwable ignored) {}
        return result;
    }
}
