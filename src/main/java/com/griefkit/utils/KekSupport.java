// SPDX-License-Identifier: GPL-3.0-or-later

package com.griefkit.utils;

import com.griefkit.modules.KekMine;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Small runtime support used by the KekMine / KekNuker ports from Musheor
 * (musheor.utils.manager.InventoryManager, musheor.modules.automation.HighwayBuilder,
 * musheor.utils.RenderUtils, musheor.utils.system.MusheorSystem.Manager and
 * musheor.modules.hud.HudInfoPlus).
 */
public final class KekSupport {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    /** Musheor's default global packet limit (Manager.globalPacketLimit). */
    public static final int PACKET_LIMIT = 1249;
    private static final long PACKET_WINDOW_MS = 4000;

    /** Musheor's Manager render defaults. */
    public static final Color renderLineColor = new Color(0, 225, 255, 200);
    public static final Color renderSideColor = new Color(0, 200, 255, 100);
    public static final ShapeMode renderShape = ShapeMode.Lines;

    private static final Deque<Long> generalPackets = new ArrayDeque<>();
    private static boolean initialized;

    /** Musheor's InventoryManager.currentlyEchestFarming; there is no EchestFarmer port here. */
    public static boolean currentlyEchestFarming = false;

    public static final PacketListener PACKET_LISTENER = new PacketListener();

    private KekSupport() {}

    public static final class PacketListener {
        @EventHandler
        public void onPacketSend(PacketEvent.Send event) {
            recordPacket();
        }
    }

    /** Subscribes the packet-rate tracker used by KekNuker's prevent-packet-kick guard. */
    public static void init() {
        if (initialized) return;
        initialized = true;
        MeteorClient.EVENT_BUS.subscribe(PACKET_LISTENER);
    }

    private static void recordPacket() {
        long now = System.currentTimeMillis();
        synchronized (generalPackets) {
            Long first;
            while ((first = generalPackets.peekFirst()) != null && now - first > PACKET_WINDOW_MS) {
                generalPackets.pollFirst();
            }
            generalPackets.addLast(now);
        }
    }

    /** Number of packets sent in the last 4 seconds, mirroring HudInfoPlus.getLastGlobalRate(). */
    public static int getLastGlobalRate() {
        long now = System.currentTimeMillis();
        synchronized (generalPackets) {
            Long first;
            while ((first = generalPackets.peekFirst()) != null && now - first > PACKET_WINDOW_MS) {
                generalPackets.pollFirst();
            }
            return generalPackets.size();
        }
    }

    public static boolean isEating() {
        return mc.player != null && mc.player.isUsingItem();
    }

    public static boolean getIsEchestFarming() {
        return false;
    }

    public static void trackMinedStat(BlockState state) {
        // Highway statistics are not tracked in this addon.
    }

    public static boolean isItemNotBrokenTool(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        int minDurability = KekMine.kekStance != null ? KekMine.kekStance.minToolDurability.get() : 25;
        return stack.getMaxDamage() - stack.getDamage() > minDurability;
    }

    public static void selectHotbarSlot(int slot) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        slot = Math.max(0, Math.min(8, slot));
        if (CompatUtils.getSelectedSlot(mc.player.getInventory()) == slot) return;
        CompatUtils.setSelectedSlot(mc.player.getInventory(), slot);
        mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
    }

    public static int findEmptyHotbarSlot() {
        if (mc.player == null) return 8;
        for (int i = 0; i <= 8; i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) return i;
        }
        return ThreadLocalRandom.current().nextInt(1, 8);
    }

    public static int moveItemstackToHotbar(ItemStack stack) {
        int dest = findEmptyHotbarSlot();
        if (mc.player == null || mc.interactionManager == null || stack == null) return dest;
        int from = -1;
        for (int i = 9; i < 36; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s == stack || (!s.isEmpty() && s.getItem() == stack.getItem())) {
                from = i;
                break;
            }
        }
        if (from != -1) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, from, dest, SlotActionType.SWAP, mc.player);
        }
        return dest;
    }

    public static void playSoundAtBlockCenter(BlockPos pos, SoundEvent sound, SoundCategory category, float volume, float pitch) {
        if (mc.world == null) return;
        //? if >=1.21.9 {
        mc.world.playSoundClient(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, category, volume, pitch, false);
        //?} else {
        /*mc.world.playSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, category, volume, pitch, false);
        *///?}
    }

    public static void playBlockBreakSound(BlockPos pos, BlockState state, float volume, float pitch) {
        BlockSoundGroup sg = state.getSoundGroup();
        playSoundAtBlockCenter(pos, sg.getBreakSound(), SoundCategory.BLOCKS, (sg.getVolume() + 1.0F) / 2.0F, sg.getPitch() * 0.8F);
    }

    // --- Rendering (Musheor RenderUtils) -------------------------------------------------------------

    public static void renderGroupedPositions(Render3DEvent event, List<BlockPos> positions) {
        renderGroupedPositions(event, positions, renderLineColor, renderSideColor, renderShape);
    }

    public static void renderGroupedPositions(Render3DEvent event, List<BlockPos> positions, Color lineColor, Color sideColor, ShapeMode shapeMode) {
        if (mc.player == null || mc.world == null) return;
        if (positions == null || positions.isEmpty()) return;

        boolean renderLines = shapeMode == ShapeMode.Lines || shapeMode == ShapeMode.Both;
        boolean renderSides = shapeMode == ShapeMode.Sides || shapeMode == ShapeMode.Both;
        if (!renderLines && !renderSides) return;

        Set<BlockPos> blockSet = new HashSet<>(positions);
        renderColorGroup(event, blockSet, renderLines, renderSides, lineColor, sideColor);
    }

    public static void renderSinglePosition(Render3DEvent event, BlockPos position) {
        renderGroupedPositions(event, List.of(position), renderLineColor, renderSideColor, renderShape);
    }

    public static void renderSinglePosition(Render3DEvent event, BlockPos position, Block defaultBlock) {
        renderSinglePosition(event, position);
    }

    public static void renderSinglePosition(Render3DEvent event, BlockPos position, Color lineColor, Color sideColor, ShapeMode shapeMode) {
        renderGroupedPositions(event, List.of(position), lineColor, sideColor, shapeMode);
    }

    private static void renderColorGroup(Render3DEvent event, Set<BlockPos> blockSet, boolean renderLines, boolean renderSides, Color lineColor, Color sideColor) {
        for (BlockPos pos : blockSet) {
            for (Direction side : Direction.values()) {
                BlockPos neighbor = pos.offset(side);
                if (!blockSet.contains(neighbor)) {
                    if (renderLines) renderFaceOutline(event, pos, side, blockSet, lineColor);
                    if (renderSides) renderFaceSide(event, pos, side, sideColor);
                }
            }
        }
    }

    private static void renderFaceOutline(Render3DEvent event, BlockPos pos, Direction side, Set<BlockPos> blockSet, Color lineColor) {
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();

        switch (side) {
            case UP, DOWN -> {
                double fy = (side == Direction.UP) ? y + 1 : y;
                if (hasCommonNeighbor(pos, side, Direction.NORTH, blockSet)) event.renderer.line(x, fy, z, x + 1, fy, z, lineColor);
                if (hasCommonNeighbor(pos, side, Direction.SOUTH, blockSet)) event.renderer.line(x, fy, z + 1, x + 1, fy, z + 1, lineColor);
                if (hasCommonNeighbor(pos, side, Direction.WEST, blockSet)) event.renderer.line(x, fy, z, x, fy, z + 1, lineColor);
                if (hasCommonNeighbor(pos, side, Direction.EAST, blockSet)) event.renderer.line(x + 1, fy, z, x + 1, fy, z + 1, lineColor);
            }
            case NORTH, SOUTH -> {
                double fz = (side == Direction.SOUTH) ? z + 1 : z;
                if (hasCommonNeighbor(pos, side, Direction.UP, blockSet)) event.renderer.line(x, y + 1, fz, x + 1, y + 1, fz, lineColor);
                if (hasCommonNeighbor(pos, side, Direction.DOWN, blockSet)) event.renderer.line(x, y, fz, x + 1, y, fz, lineColor);
                if (hasCommonNeighbor(pos, side, Direction.WEST, blockSet)) event.renderer.line(x, y, fz, x, y + 1, fz, lineColor);
                if (hasCommonNeighbor(pos, side, Direction.EAST, blockSet)) event.renderer.line(x + 1, y, fz, x + 1, y + 1, fz, lineColor);
            }
            case WEST, EAST -> {
                double fx = (side == Direction.EAST) ? x + 1 : x;
                if (hasCommonNeighbor(pos, side, Direction.UP, blockSet)) event.renderer.line(fx, y + 1, z, fx, y + 1, z + 1, lineColor);
                if (hasCommonNeighbor(pos, side, Direction.DOWN, blockSet)) event.renderer.line(fx, y, z, fx, y, z + 1, lineColor);
                if (hasCommonNeighbor(pos, side, Direction.NORTH, blockSet)) event.renderer.line(fx, y, z, fx, y + 1, z, lineColor);
                if (hasCommonNeighbor(pos, side, Direction.SOUTH, blockSet)) event.renderer.line(fx, y, z + 1, fx, y + 1, z + 1, lineColor);
            }
        }
    }

    private static void renderFaceSide(Render3DEvent event, BlockPos pos, Direction side, Color sideColor) {
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();

        switch (side) {
            case UP -> event.renderer.quad(x, y + 1, z, x + 1, y + 1, z, x + 1, y + 1, z + 1, x, y + 1, z + 1, sideColor);
            case DOWN -> event.renderer.quad(x, y, z, x, y, z + 1, x + 1, y, z + 1, x + 1, y, z, sideColor);
            case NORTH -> event.renderer.quad(x, y, z, x + 1, y, z, x + 1, y + 1, z, x, y + 1, z, sideColor);
            case SOUTH -> event.renderer.quad(x, y, z + 1, x, y + 1, z + 1, x + 1, y + 1, z + 1, x + 1, y, z + 1, sideColor);
            case WEST -> event.renderer.quad(x, y, z, x, y + 1, z, x, y + 1, z + 1, x, y, z + 1, sideColor);
            case EAST -> event.renderer.quad(x + 1, y, z, x + 1, y, z + 1, x + 1, y + 1, z + 1, x + 1, y + 1, z, sideColor);
        }
    }

    private static boolean hasCommonNeighbor(BlockPos pos, Direction face, Direction edgeDir, Set<BlockPos> blockSet) {
        return !blockSet.contains(pos.offset(edgeDir)) || blockSet.contains(pos.offset(face).offset(edgeDir));
    }
}
