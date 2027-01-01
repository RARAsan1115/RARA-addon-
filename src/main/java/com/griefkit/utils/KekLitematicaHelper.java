// SPDX-License-Identifier: GPL-3.0-or-later

package com.griefkit.utils;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reflective Litematica integration for the KekNuker port (Musheor's
 * musheor.compat.LitematicaHelperImpl wrong-block helpers). Never touches Litematica
 * classes directly, so it compiles and runs without Litematica or malilib installed.
 */
public final class KekLitematicaHelper {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private static boolean tried;
    private static boolean loaded;

    private static Method getSchematicWorldMethod;
    private static Method getBlockStateMethod;
    private static Method getPlacementManagerMethod;
    private static Method getAllPlacementsMethod;
    private static Method getSubRegionBoxesMethod;
    private static Object requiredEnabledAny;
    private static Method boxGetPos1Method;
    private static Method boxGetPos2Method;
    private static Method getRenderLayerRangeMethod;
    private static Method isPositionWithinRangeMethod;

    private KekLitematicaHelper() {}

    private static synchronized void ensureInit() {
        if (tried) return;
        tried = true;
        if (!ModCompatibility.isLitematicaAvailable()) return;

        try {
            Class<?> handlerClass = Class.forName("fi.dy.masa.litematica.world.SchematicWorldHandler");
            Class<?> worldSchematicClass = Class.forName("fi.dy.masa.litematica.world.WorldSchematic");
            getSchematicWorldMethod = handlerClass.getMethod("getSchematicWorld");
            getBlockStateMethod = worldSchematicClass.getMethod("getBlockState", BlockPos.class);

            Class<?> dataManagerClass = Class.forName("fi.dy.masa.litematica.data.DataManager");
            getPlacementManagerMethod = dataManagerClass.getMethod("getSchematicPlacementManager");

            Class<?> placementClass = Class.forName("fi.dy.masa.litematica.schematic.placement.SchematicPlacement");
            // getSubRegionBoxes(RequiredEnabled) - the RequiredEnabled enum moved between packages
            // across Litematica versions (selection -> schematic.placement), so resolve it from the signature.
            for (Method candidate : placementClass.getMethods()) {
                if (!candidate.getName().equals("getSubRegionBoxes") || candidate.getParameterCount() != 1) continue;
                Class<?> paramType = candidate.getParameterTypes()[0];
                if (!paramType.isEnum()) continue;
                for (Object constant : paramType.getEnumConstants()) {
                    if (constant instanceof Enum<?> e && e.name().equals("ANY")) {
                        requiredEnabledAny = constant;
                        getSubRegionBoxesMethod = candidate;
                        break;
                    }
                }
                if (getSubRegionBoxesMethod != null) break;
            }
            if (requiredEnabledAny == null || getSubRegionBoxesMethod == null) return;

            Class<?> boxClass = Class.forName("fi.dy.masa.litematica.selection.Box");
            boxGetPos1Method = boxClass.getMethod("getPos1");
            boxGetPos2Method = boxClass.getMethod("getPos2");

            loaded = true;
        } catch (Throwable ignored) {
            loaded = false;
        }

        // Optional render-layer range; absence only disables that one filter.
        // Derive the LayerRange type from DataManager's return type because malilib moved it
        // between fi.dy.masa.malilib.util and fi.dy.masa.malilib.util.position.
        try {
            Class<?> dataManagerClass = Class.forName("fi.dy.masa.litematica.data.DataManager");
            getRenderLayerRangeMethod = dataManagerClass.getMethod("getRenderLayerRange");
            Class<?> layerRangeClass = getRenderLayerRangeMethod.getReturnType();
            isPositionWithinRangeMethod = layerRangeClass.getMethod("isPositionWithinRange", BlockPos.class);
        } catch (Throwable ignored) {
            getRenderLayerRangeMethod = null;
            isPositionWithinRangeMethod = null;
        }
    }

    public static boolean isLoaded() {
        ensureInit();
        return loaded;
    }

    private static Object resolvePlacementManager() throws Exception {
        if (getPlacementManagerMethod == null) return null;
        Object manager = getPlacementManagerMethod.invoke(null);
        if (manager == null) return null;
        if (getAllPlacementsMethod == null) {
            getAllPlacementsMethod = manager.getClass().getMethod("getAllSchematicsPlacements");
        }
        return manager;
    }

    /** World positions within {@code range} of the player where the world has a wrong block. */
    public static List<BlockPos> getWrongSchematicBlocks(double range, boolean ignoreAir) {
        List<BlockPos> wrongBlocks = new ArrayList<>();
        if (!isLoaded() || mc.player == null || mc.world == null) return wrongBlocks;
        Set<BlockPos> seen = new HashSet<>();

        try {
            Object schematicWorld = getSchematicWorldMethod.invoke(null);
            if (schematicWorld == null) return wrongBlocks;
            Object placementManager = resolvePlacementManager();
            if (placementManager == null) return wrongBlocks;
            Object placements = getAllPlacementsMethod.invoke(placementManager);
            if (!(placements instanceof Iterable<?> placementIterable)) return wrongBlocks;

            for (Object placement : placementIterable) {
                if (placement == null) continue;
                Object boxes = getSubRegionBoxesMethod.invoke(placement, requiredEnabledAny);
                if (!(boxes instanceof Map<?, ?> boxMap) || boxMap.isEmpty()) continue;

                for (Object box : boxMap.values()) {
                    if (box == null) continue;
                    BlockPos pos1 = (BlockPos) boxGetPos1Method.invoke(box);
                    BlockPos pos2 = (BlockPos) boxGetPos2Method.invoke(box);
                    if (pos1 == null || pos2 == null) continue;

                    int regionMinX = Math.min(pos1.getX(), pos2.getX()), regionMaxX = Math.max(pos1.getX(), pos2.getX());
                    int regionMinY = Math.min(pos1.getY(), pos2.getY()), regionMaxY = Math.max(pos1.getY(), pos2.getY());
                    int regionMinZ = Math.min(pos1.getZ(), pos2.getZ()), regionMaxZ = Math.max(pos1.getZ(), pos2.getZ());

                    int px = mc.player.getBlockX(), py = mc.player.getBlockY(), pz = mc.player.getBlockZ();
                    int minX = Math.max(regionMinX, px - 16), maxX = Math.min(regionMaxX, px + 16);
                    int minY = Math.max(regionMinY, py - 16), maxY = Math.min(regionMaxY, py + 16);
                    int minZ = Math.max(regionMinZ, pz - 16), maxZ = Math.min(regionMaxZ, pz + 16);
                    if (minX > maxX || minY > maxY || minZ > maxZ) continue;

                    for (int x = minX; x <= maxX; x++) {
                        for (int y = minY; y <= maxY; y++) {
                            for (int z = minZ; z <= maxZ; z++) {
                                BlockPos worldPos = new BlockPos(x, y, z);
                                BlockState currentState = mc.world.getBlockState(worldPos);
                                if (currentState.isAir()) continue;
                                if (!inRangeOf(worldPos, range)) continue;

                                Object schematicObj = getBlockStateMethod.invoke(schematicWorld, worldPos);
                                if (!(schematicObj instanceof BlockState schematicState)) continue;
                                if (ignoreAir && schematicState.isAir()) continue;

                                if (schematicState != currentState && seen.add(worldPos)) {
                                    wrongBlocks.add(worldPos);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return wrongBlocks;
    }

    /** World positions inside [min, max] where the world block differs from the schematic. */
    public static List<BlockPos> getWrongBlocksInBox(BlockPos min, BlockPos max, boolean ignoreAir, int maxResults) {
        List<BlockPos> result = new ArrayList<>();
        if (!isLoaded() || mc.world == null) return result;
        Set<BlockPos> seen = new HashSet<>();

        try {
            Object schematicWorld = getSchematicWorldMethod.invoke(null);
            if (schematicWorld == null) return result;
            Object placementManager = resolvePlacementManager();
            if (placementManager == null) return result;
            Object placements = getAllPlacementsMethod.invoke(placementManager);
            if (!(placements instanceof Iterable<?> placementIterable)) return result;

            outer:
            for (Object placement : placementIterable) {
                if (placement == null) continue;
                Object boxes = getSubRegionBoxesMethod.invoke(placement, requiredEnabledAny);
                if (!(boxes instanceof Map<?, ?> boxMap) || boxMap.isEmpty()) continue;

                for (Object box : boxMap.values()) {
                    if (box == null) continue;
                    BlockPos pos1 = (BlockPos) boxGetPos1Method.invoke(box);
                    BlockPos pos2 = (BlockPos) boxGetPos2Method.invoke(box);
                    if (pos1 == null || pos2 == null) continue;

                    int scanMinX = Math.max(Math.min(pos1.getX(), pos2.getX()), min.getX());
                    int scanMaxX = Math.min(Math.max(pos1.getX(), pos2.getX()), max.getX());
                    int scanMinY = Math.max(Math.min(pos1.getY(), pos2.getY()), min.getY());
                    int scanMaxY = Math.min(Math.max(pos1.getY(), pos2.getY()), max.getY());
                    int scanMinZ = Math.max(Math.min(pos1.getZ(), pos2.getZ()), min.getZ());
                    int scanMaxZ = Math.min(Math.max(pos1.getZ(), pos2.getZ()), max.getZ());
                    if (scanMinX > scanMaxX || scanMinY > scanMaxY || scanMinZ > scanMaxZ) continue;

                    for (int x = scanMinX; x <= scanMaxX; x++) {
                        for (int y = scanMinY; y <= scanMaxY; y++) {
                            for (int z = scanMinZ; z <= scanMaxZ; z++) {
                                if (result.size() >= maxResults) break outer;
                                BlockPos worldPos = new BlockPos(x, y, z);
                                BlockState currentState = mc.world.getBlockState(worldPos);
                                if (currentState.isAir()) continue;

                                Object schematicObj = getBlockStateMethod.invoke(schematicWorld, worldPos);
                                if (!(schematicObj instanceof BlockState schematicState)) continue;
                                if (ignoreAir && schematicState.isAir()) continue;
                                if (schematicState != currentState && seen.add(worldPos)) result.add(worldPos);
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return result;
    }

    public static boolean isPositionInRenderLayer(BlockPos pos) {
        ensureInit();
        if (getRenderLayerRangeMethod == null || isPositionWithinRangeMethod == null) return true;
        try {
            Object renderRange = getRenderLayerRangeMethod.invoke(null);
            if (renderRange == null) return true;
            Object value = isPositionWithinRangeMethod.invoke(renderRange, pos);
            return !(value instanceof Boolean b) || b;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static boolean inRangeOf(BlockPos pos, double range) {
        if (mc.player == null) return false;
        Vec3d eye = mc.player.getEyePos();
        double cx = Math.max(pos.getX(), Math.min(eye.x, pos.getX() + 1.0));
        double cy = Math.max(pos.getY(), Math.min(eye.y, pos.getY() + 1.0));
        double cz = Math.max(pos.getZ(), Math.min(eye.z, pos.getZ() + 1.0));
        double dx = eye.x - cx, dy = eye.y - cy, dz = eye.z - cz;
        return dx * dx + dy * dy + dz * dz <= range * range;
    }
}
