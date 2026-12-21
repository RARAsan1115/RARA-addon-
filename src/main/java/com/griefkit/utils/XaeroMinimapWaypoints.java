/*
 * Decompiled with CFR 0.152.
 */
package com.griefkit.utils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

public final class XaeroMinimapWaypoints {
    private static boolean initialized;
    private static boolean available;
    private static Object minimapModule;
    private static Method getCurrentSession;
    private static Method getWorldManager;
    private static Method getDimensionHelper;
    private static Method getDimensionDivision;
    private static Method getCurrentWorld;
    private static Method getCurrentWaypointSet;
    private static Method addWaypoint;
    private static Method removeWaypoint;
    private static Constructor<?> waypointConstructor;
    private static Class<? extends Enum> colorClass;
    private static Object purposeNormal;

    private XaeroMinimapWaypoints() {
    }

    public static synchronized boolean isAvailable() {
        XaeroMinimapWaypoints.init();
        return available;
    }

    public static Handle addTemporary(int x, int y, int z, String name, String initials, String colorName) {
        if (!XaeroMinimapWaypoints.isAvailable()) {
            return null;
        }
        try {
            return XaeroMinimapWaypoints.addTemporaryChecked(x, y, z, name, initials, colorName, true);
        }
        catch (Throwable ignored) {
            return null;
        }
    }

    public static Handle addTemporaryChecked(int x, int y, int z, String name, String initials, String colorName, boolean includeY) throws ReflectiveOperationException {
        if (!XaeroMinimapWaypoints.isAvailable()) {
            throw new IllegalStateException("Xaero's Minimap waypoint API is unavailable");
        }
        Object session = getCurrentSession.invoke(minimapModule, new Object[0]);
        if (session == null) {
            throw new IllegalStateException("Xaero's Minimap session is unavailable");
        }
        Object manager = getWorldManager.invoke(session, new Object[0]);
        if (manager == null) {
            throw new IllegalStateException("Xaero's Minimap world manager is unavailable");
        }
        Object world = getCurrentWorld.invoke(manager, new Object[0]);
        if (world == null) {
            throw new IllegalStateException("Xaero's Minimap world is unavailable");
        }
        Object set = getCurrentWaypointSet.invoke(world, new Object[0]);
        if (set == null) {
            throw new IllegalStateException("Xaero's Minimap waypoint set is unavailable");
        }
        Object helper = getDimensionHelper.invoke(session, new Object[0]);
        if (helper == null) {
            throw new IllegalStateException("Xaero's Minimap dimension helper is unavailable");
        }
        double division = (Double)getDimensionDivision.invoke(helper, world);
        int worldX = (int)Math.floor((double)x * division);
        int worldZ = (int)Math.floor((double)z * division);
        Enum color = Enum.valueOf(colorClass, colorName);
        Object waypoint = waypointConstructor.newInstance(worldX, y, worldZ, name, initials, color, purposeNormal, true, includeY);
        addWaypoint.invoke(set, waypoint);
        return new Handle(set, waypoint);
    }

    public static void removeChecked(Handle handle) throws ReflectiveOperationException {
        removeWaypoint.invoke(handle.waypointSet(), handle.waypoint());
    }

    public static void remove(Handle handle) {
        if (handle == null || !XaeroMinimapWaypoints.isAvailable()) {
            return;
        }
        try {
            removeWaypoint.invoke(handle.waypointSet(), handle.waypoint());
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            Class<?> modules = Class.forName("xaero.hud.minimap.BuiltInHudModules");
            minimapModule = modules.getField("MINIMAP").get(null);
            getCurrentSession = Class.forName("xaero.hud.module.HudModule").getMethod("getCurrentSession", new Class[0]);
            Class<?> sessionClass = Class.forName("xaero.hud.minimap.module.MinimapSession");
            getWorldManager = sessionClass.getMethod("getWorldManager", new Class[0]);
            getCurrentWorld = Class.forName("xaero.hud.minimap.world.MinimapWorldManager").getMethod("getCurrentWorld", new Class[0]);
            Class<?> worldClass = Class.forName("xaero.hud.minimap.world.MinimapWorld");
            getCurrentWaypointSet = worldClass.getMethod("getCurrentWaypointSet", new Class[0]);
            getDimensionHelper = sessionClass.getMethod("getDimensionHelper", new Class[0]);
            getDimensionDivision = Class.forName("xaero.hud.minimap.world.MinimapDimensionHelper").getMethod("getDimensionDivision", worldClass);
            Class<?> waypointClass = Class.forName("xaero.common.minimap.waypoints.Waypoint");
            Class<?> setClass = Class.forName("xaero.hud.minimap.waypoint.set.WaypointSet");
            addWaypoint = setClass.getMethod("add", waypointClass);
            removeWaypoint = setClass.getMethod("remove", waypointClass);
            colorClass = (Class<? extends Enum>)Class.forName("xaero.hud.minimap.waypoint.WaypointColor");
            Class<?> purposeClass = Class.forName("xaero.hud.minimap.waypoint.WaypointPurpose");
            purposeNormal = Enum.valueOf((Class)purposeClass, "NORMAL");
            waypointConstructor = waypointClass.getConstructor(Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class, colorClass, purposeClass, Boolean.TYPE, Boolean.TYPE);
            available = true;
        }
        catch (Throwable ignored) {
            available = false;
        }
    }

    public record Handle(Object waypointSet, Object waypoint) {
    }
}

