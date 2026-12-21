/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.render.Render3DEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.renderer.ShapeMode
 *  meteordevelopment.meteorclient.settings.BlockListSetting$Builder
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.ColorSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.KeybindSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.utils.misc.Keybind
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockState
 *  net.minecraft.block.FallingBlock
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.entity.Entity
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.registry.Registries
 *  net.minecraft.sound.BlockSoundGroup
 *  net.minecraft.sound.SoundCategory
 *  net.minecraft.util.ActionResult
 *  net.minecraft.util.Hand
 *  net.minecraft.util.Identifier
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.BlockPos$Mutable
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.util.shape.VoxelShape
 *  net.minecraft.world.BlockView
 */
package com.griefkit.modules;

import com.griefkit.GriefKit;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BlockListSetting;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.KeybindSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

public class Groundwork
extends Module {
    private final SettingGroup sgGeneral;
    private final SettingGroup sgScaffold;
    private final SettingGroup sgSurround;
    private final SettingGroup sgRender;
    private final Setting<MainMode> mainMode;
    private final Setting<List<Block>> blockList;
    private final Setting<ListMode> listMode;
    private final Setting<Boolean> randomizeBlocks;
    private final Setting<Boolean> autoReplenish;
    private final Setting<Integer> replenishThreshold;
    private final Setting<Double> reach;
    private final Setting<Integer> placeDelay;
    private final Setting<Boolean> fastMode;
    private final Setting<Boolean> pauseOnShift;
    private final Setting<ScaffoldMode> scaffoldMode;
    private final Setting<Keybind> scaffoldKey;
    private final Setting<Boolean> requireFlying;
    private final Setting<Boolean> airPlace;
    private final Setting<Boolean> buildPlatform;
    private final Setting<Integer> platformWaitTime;
    private final Setting<Boolean> scaffoldSilentSwing;
    private final Setting<Integer> scaffoldDelay;
    private final Setting<Integer> scaffoldLookAhead;
    private final Setting<Double> scaffoldYOffset;
    private final Setting<SurroundTarget> surroundTarget;
    private final Setting<Boolean> openTop;
    private final Setting<Boolean> placeBottom;
    private final Setting<Integer> surroundDelay;
    private final Setting<Boolean> renderPlacements;
    private final Setting<ShapeMode> shapeMode;
    private final Setting<SettingColor> sideColor;
    private final Setting<SettingColor> lineColor;
    private final Setting<Integer> glowLayers;
    private final Setting<Double> glowSpread;
    private final Setting<Integer> glowBaseAlpha;
    private static final double EDGE_THRESHOLD = 0.85;
    private static final double STEP_DISTANCE = 0.25;
    private static final double EXTEND_DISTANCE = 1.0;
    private static final int MARK_LIFETIME = 10;
    private static final int PLATFORM_VERIFY_DELAY = 5;
    private static final int MAX_PLATFORM_RETRIES = 3;
    private final Deque<BlockPos> placementQueue;
    private final Map<BlockPos, Integer> recentPlacements;
    private final BlockPos.Mutable checkingPos;
    private int tickCounter;
    private int currentTimer;
    private int groundworkLayer;
    private boolean scaffoldToggled;
    private boolean queuedSinglePlace;
    private boolean queuedToggle;
    private int scaffoldCooldown;
    private boolean isPlatformBuilding;
    private boolean platformTriggered;
    private int platformWaitTimer;
    private int platformPlaceDelay;
    private int platformVerifyTimer;
    private int platformRetryCount;
    private final List<BlockPos> platformQueue;
    private final List<BlockPos> platformTargets;
    private int surroundCooldown;
    private boolean notifiedOutOfBlocks;
    private Block lastPlacedBlock;
    private int lastPlacedHotbarSlot;

    private static Block optBlock(String path) {
        Identifier id = Identifier.ofVanilla((String)path);
        return Registries.BLOCK.containsId(id) ? (Block)Registries.BLOCK.get(id) : null;
    }

    public Groundwork() {
        super(Categories.Movement, "scaffold", "Dynamically places blocks under your feet to bridge gaps, scaffold, and surround.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgScaffold = this.settings.createGroup("Scaffold");
        this.sgSurround = this.settings.createGroup("Surround");
        this.sgRender = this.settings.createGroup("Render");
        this.mainMode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("mode")).description("Bridge = standard 1-wide groundwork. DoubleBridge = 2-wide groundwork. Scaffold = mid-air elytra placement. Surround = box in targets.")).defaultValue(MainMode.Bridge)).build());
        this.blockList = this.sgGeneral.add((Setting)((BlockListSetting.Builder)((BlockListSetting.Builder)new BlockListSetting.Builder().name("block-list")).description("Which blocks are allowed to be used for groundwork.")).build());
        this.listMode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("list-mode")).description("Whether to treat the block list as a whitelist or blacklist.")).defaultValue(ListMode.Whitelist)).build());
        this.randomizeBlocks = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("randomize-blocks")).description("Randomly picks a block from the available valid blocks in your hotbar when placing.")).defaultValue(false)).visible(() -> this.blockList.get() != null && ((List)this.blockList.get()).size() > 1)).build());
        this.autoReplenish = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-replenish")).description("Automatically moves whitelisted blocks from your inventory to your hotbar.")).defaultValue(true)).build());
        this.replenishThreshold = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("replenish-threshold")).description("The stack count at which to trigger auto-replenish.")).defaultValue(16)).min(1).sliderMax(63).visible(() -> this.autoReplenish.get())).build());
        this.reach = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("reach")).description("Maximum horizontal distance from the player to place blocks.")).defaultValue(2.0).min(1.0).sliderMax(5.0).build());
        this.placeDelay = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("place-delay")).description("Tick delay between block placements.")).defaultValue(3)).min(1).sliderMax(10).visible(this::isBridgeMode)).build());
        this.fastMode = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("fast-mode")).description("Drops delay to 1 tick when nearing an edge to prevent falling.")).defaultValue(true)).visible(this::isBridgeMode)).build());
        this.pauseOnShift = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-shift")).description("Pauses block placement while holding shift (sneak).")).defaultValue(true)).visible(this::isBridgeMode)).build());
        this.scaffoldMode = this.sgScaffold.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("scaffold-mode")).description("Single = one block per key press. Hold = continuous while key is held. Toggle = continuous until toggled off.")).defaultValue(ScaffoldMode.Hold)).visible(() -> this.mainMode.get() == MainMode.Scaffold)).build());
        this.scaffoldKey = this.sgScaffold.add((Setting)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)new KeybindSetting.Builder().name("scaffold-key")).description("Key to activate scaffold placement.")).defaultValue(Keybind.none())).visible(() -> this.mainMode.get() == MainMode.Scaffold && this.scaffoldMode.get() != ScaffoldMode.Disabled)).action(() -> {
            if (this.mc.currentScreen != null) {
                return;
            }
            if (this.mc.player == null || this.mc.world == null) {
                return;
            }
            if (this.scaffoldMode.get() == ScaffoldMode.Single) {
                this.queuedSinglePlace = true;
            } else if (this.scaffoldMode.get() == ScaffoldMode.Toggle) {
                this.queuedToggle = true;
            }
        }).build());
        this.requireFlying = this.sgScaffold.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("require-flying")).description("Only place blocks while gliding with elytra.")).defaultValue(true)).visible(() -> this.mainMode.get() == MainMode.Scaffold && this.scaffoldMode.get() != ScaffoldMode.Disabled)).build());
        this.airPlace = this.sgScaffold.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("air-place")).description("Lets you place blocks in mid-air without needing a solid block to click against.")).defaultValue(true)).visible(() -> this.mainMode.get() == MainMode.Scaffold && this.scaffoldMode.get() != ScaffoldMode.Disabled)).build());
        this.buildPlatform = this.sgScaffold.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("build-platform")).description("Builds a 5x5 platform around the mid-air placed block, then checks for and retries missed blocks. Ignored if in a hole.")).defaultValue(false)).visible(() -> this.mainMode.get() == MainMode.Scaffold && this.scaffoldMode.get() != ScaffoldMode.Disabled && (Boolean)this.airPlace.get() != false)).build());
        this.platformWaitTime = this.sgScaffold.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("platform-wait-time")).description("Seconds to wait before automatically building the 5x5 platform.")).defaultValue(3)).min(0).sliderMax(10).visible(() -> this.mainMode.get() == MainMode.Scaffold && this.scaffoldMode.get() != ScaffoldMode.Disabled && (Boolean)this.airPlace.get() != false && (Boolean)this.buildPlatform.get() != false)).build());
        this.scaffoldSilentSwing = this.sgScaffold.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("silent-swap-and-swing")).description("Silently swap to the block and swing your hand when placing.")).defaultValue(true)).visible(() -> this.mainMode.get() == MainMode.Scaffold && this.scaffoldMode.get() != ScaffoldMode.Disabled)).build());
        this.scaffoldDelay = this.sgScaffold.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("delay")).description("Ticks between placements in Hold / Toggle mode.")).defaultValue(2)).min(0).sliderMax(20).visible(() -> this.mainMode.get() == MainMode.Scaffold && (this.scaffoldMode.get() == ScaffoldMode.Hold || this.scaffoldMode.get() == ScaffoldMode.Toggle))).build());
        this.scaffoldLookAhead = this.sgScaffold.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("look-ahead")).description("How many blocks ahead of your position to place (based on horizontal facing). 0 = directly below.")).defaultValue(0)).min(0).sliderMax(5).visible(() -> this.mainMode.get() == MainMode.Scaffold && this.scaffoldMode.get() != ScaffoldMode.Disabled)).build());
        this.scaffoldYOffset = this.sgScaffold.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("y-offset")).description("Vertical offset (in blocks) below the player to place at. 1 = directly under feet.")).defaultValue(1.0).min(0.0).sliderMax(5.0).visible(() -> this.mainMode.get() == MainMode.Scaffold && this.scaffoldMode.get() != ScaffoldMode.Disabled)).build());
        this.surroundTarget = this.sgSurround.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("target")).description("Who to surround.")).defaultValue(SurroundTarget.Self)).visible(() -> this.mainMode.get() == MainMode.Surround)).build());
        this.openTop = this.sgSurround.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("open-top")).description("Leaves the block above the target open. Useful for placing an ender chest.")).defaultValue(true)).visible(() -> this.mainMode.get() == MainMode.Surround)).build());
        this.placeBottom = this.sgSurround.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("place-bottom")).description("Also places a block under the target.")).defaultValue(false)).visible(() -> this.mainMode.get() == MainMode.Surround)).build());
        this.surroundDelay = this.sgSurround.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("delay")).description("Tick delay between placements when surrounding.")).defaultValue(2)).min(0).sliderMax(10).visible(() -> this.mainMode.get() == MainMode.Surround)).build());
        this.renderPlacements = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render")).description("Highlights blocks that are queued or recently placed.")).defaultValue(true)).build());
        this.shapeMode = this.sgRender.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("shape-mode")).description("How the core target box is drawn.")).defaultValue(ShapeMode.Both)).visible(() -> this.renderPlacements.get())).build());
        this.sideColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("side-color")).description("The fill color for rendered blocks.")).defaultValue(new SettingColor(255, 255, 255, 32)).visible(() -> this.renderPlacements.get())).build());
        this.lineColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("line-color")).description("The outline color for rendered blocks.")).defaultValue(new SettingColor(255, 255, 255, 255)).visible(() -> this.renderPlacements.get())).build());
        this.glowLayers = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("glow-layers")).description("Number of bloom layers rendered around each placement.")).defaultValue(4)).min(1).sliderMax(8).visible(() -> this.renderPlacements.get())).build());
        this.glowSpread = this.sgRender.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("glow-spread")).description("How far each bloom layer expands outward (in blocks).")).defaultValue(0.04).min(0.01).sliderMax(0.15).visible(() -> this.renderPlacements.get())).build());
        this.glowBaseAlpha = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("glow-base-alpha")).description("Alpha of the innermost glow layer (0-255).")).defaultValue(60)).min(10).sliderMax(150).visible(() -> this.renderPlacements.get())).build());
        this.placementQueue = new ArrayDeque<BlockPos>();
        this.recentPlacements = new HashMap<BlockPos, Integer>();
        this.checkingPos = new BlockPos.Mutable();
        this.tickCounter = 0;
        this.currentTimer = 0;
        this.groundworkLayer = 0;
        this.scaffoldToggled = false;
        this.queuedSinglePlace = false;
        this.queuedToggle = false;
        this.scaffoldCooldown = 0;
        this.isPlatformBuilding = false;
        this.platformTriggered = false;
        this.platformWaitTimer = 0;
        this.platformPlaceDelay = 0;
        this.platformVerifyTimer = -1;
        this.platformRetryCount = 0;
        this.platformQueue = new ArrayList<BlockPos>();
        this.platformTargets = new ArrayList<BlockPos>();
        this.surroundCooldown = 0;
        this.notifiedOutOfBlocks = false;
        this.lastPlacedBlock = null;
        this.lastPlacedHotbarSlot = -1;
    }

    private boolean isBridgeMode() {
        return this.mainMode.get() == MainMode.Bridge || this.mainMode.get() == MainMode.DoubleBridge;
    }

    public void onActivate() {
        this.resetState();
        this.resetScaffoldState();
        this.currentTimer = (Integer)this.placeDelay.get();
        this.groundworkLayer = this.mc.player == null ? 0 : this.getPlayerLayerY();
    }

    public void onDeactivate() {
        this.resetState();
        this.resetScaffoldState();
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.player == null || this.mc.world == null || this.mc.interactionManager == null) {
            return;
        }
        if (this.mc.currentScreen != null) {
            return;
        }
        this.handleAutoReplenish();
        if (this.mainMode.get() == MainMode.Surround) {
            this.handleSurround();
            return;
        }
        if (this.mainMode.get() == MainMode.Scaffold) {
            if (!this.isScaffoldActive() && !this.isPlatformBuilding && this.platformWaitTimer == 0) {
                this.platformTriggered = false;
            }
            this.handlePlatformBuilding();
            if (this.isPlatformBuilding) {
                this.placementQueue.clear();
                return;
            }
            boolean scaffoldPlaced = this.handleScaffold();
            if (scaffoldPlaced || this.isScaffoldActive()) {
                this.placementQueue.clear();
                return;
            }
            return;
        }
        if (((Boolean)this.pauseOnShift.get()).booleanValue() && this.mc.player.isSneaking()) {
            this.placementQueue.clear();
            return;
        }
        ++this.tickCounter;
        int playerLayer = this.getPlayerLayerY();
        if (this.groundworkLayer != playerLayer) {
            this.groundworkLayer = playerLayer;
            this.placementQueue.clear();
        }
        this.cleanState();
        this.collectBlocks();
        if (++this.currentTimer < this.getDynamicDelay()) {
            return;
        }
        BlockPos target = this.getNextValidBlock();
        if (target == null) {
            return;
        }
        int slot = this.findValidSlot(target);
        if (slot == -1) {
            this.placementQueue.addFirst(target);
            return;
        }
        if (this.placeBlock(target, slot)) {
            this.currentTimer = 0;
            this.recentPlacements.put(target, this.tickCounter);
        }
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (!((Boolean)this.renderPlacements.get()).booleanValue() || this.mc.world == null) {
            return;
        }
        for (BlockPos pos : this.placementQueue) {
            this.renderGlowBox(event, pos);
        }
        for (BlockPos pos : this.recentPlacements.keySet()) {
            if (this.placementQueue.contains(pos)) continue;
            this.renderGlowBox(event, pos);
        }
    }

    private void handleSurround() {
        if (this.surroundCooldown > 0) {
            --this.surroundCooldown;
            return;
        }
        AbstractClientPlayerEntity target = this.mc.player;
        if (this.surroundTarget.get() == SurroundTarget.Others && (target = this.mc.world.getPlayers().stream().filter(p -> p != this.mc.player && p.isAlive() && (double)p.distanceTo(this.mc.player) <= 5.0).min(Comparator.comparingDouble(p -> p.distanceTo(this.mc.player))).orElse(null)) == null) {
            return;
        }
        BlockPos basePos = target.getBlockPos();
        ArrayList<BlockPos> positions = new ArrayList<BlockPos>();
        positions.add(basePos.north());
        positions.add(basePos.south());
        positions.add(basePos.east());
        positions.add(basePos.west());
        if (!((Boolean)this.openTop.get()).booleanValue()) {
            positions.add(basePos.up());
        }
        if (((Boolean)this.placeBottom.get()).booleanValue()) {
            positions.add(basePos.down());
        }
        for (BlockPos pos : positions) {
            int slot;
            if (!this.mc.world.getBlockState(pos).isReplaceable() || (slot = this.findValidSlot(pos)) == -1) continue;
            if (this.placeBlock(pos, slot)) {
                this.recentPlacements.put(pos.toImmutable(), this.tickCounter);
                this.surroundCooldown = (Integer)this.surroundDelay.get();
            }
            return;
        }
    }

    private void resetState() {
        this.placementQueue.clear();
        this.recentPlacements.clear();
        this.currentTimer = 0;
        this.tickCounter = 0;
        this.notifiedOutOfBlocks = false;
        this.lastPlacedBlock = null;
        this.lastPlacedHotbarSlot = -1;
    }

    private void collectBlocks() {
        if (this.mainMode.get() == MainMode.DoubleBridge) {
            Direction facing = this.mc.player.getHorizontalFacing();
            Vec3d perp = facing == Direction.NORTH || facing == Direction.SOUTH ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 0.0, 1.0);
            this.addBlockToQueue(BlockPos.ofFloored((double)(this.mc.player.getX() + perp.x * 0.5), (double)this.groundworkLayer, (double)(this.mc.player.getZ() + perp.z * 0.5)), true);
            this.addBlockToQueue(BlockPos.ofFloored((double)(this.mc.player.getX() - perp.x * 0.5), (double)this.groundworkLayer, (double)(this.mc.player.getZ() - perp.z * 0.5)), true);
            Vec3d movement = this.getMovementVector();
            if (movement.lengthSquared() == 0.0) {
                return;
            }
            for (double i = 0.25; i <= 1.001; i += 0.25) {
                double targetX = this.mc.player.getX() + movement.x * i;
                double targetZ = this.mc.player.getZ() + movement.z * i;
                this.addBlockToQueue(BlockPos.ofFloored((double)(targetX + perp.x * 0.5), (double)this.groundworkLayer, (double)(targetZ + perp.z * 0.5)), false);
                this.addBlockToQueue(BlockPos.ofFloored((double)(targetX - perp.x * 0.5), (double)this.groundworkLayer, (double)(targetZ - perp.z * 0.5)), false);
            }
        } else {
            this.addBlockToQueue(BlockPos.ofFloored((double)this.mc.player.getX(), (double)this.groundworkLayer, (double)this.mc.player.getZ()), true);
            Vec3d movement = this.getMovementVector();
            if (movement.lengthSquared() == 0.0) {
                return;
            }
            for (double i = 0.25; i <= 1.001; i += 0.25) {
                double targetX = this.mc.player.getX() + movement.x * i;
                double targetZ = this.mc.player.getZ() + movement.z * i;
                this.addBlockToQueue(BlockPos.ofFloored((double)targetX, (double)this.groundworkLayer, (double)targetZ), false);
            }
        }
    }

    private void addBlockToQueue(BlockPos pos, boolean priority) {
        BlockPos immutable = pos.toImmutable();
        if (!this.isBlockOpen(immutable) || this.placementQueue.contains(immutable) || this.recentPlacements.containsKey(immutable)) {
            return;
        }
        if (priority) {
            this.placementQueue.addFirst(immutable);
        } else {
            this.placementQueue.addLast(immutable);
        }
    }

    private BlockPos getNextValidBlock() {
        while (!this.placementQueue.isEmpty()) {
            BlockPos pos = this.placementQueue.pollFirst();
            if (!this.isBlockValid(pos)) continue;
            return pos;
        }
        return null;
    }

    private void cleanState() {
        this.placementQueue.removeIf(pos -> !this.isBlockValid((BlockPos)pos));
        this.recentPlacements.entrySet().removeIf(entry -> {
            BlockPos pos = (BlockPos)entry.getKey();
            return !this.isBlockOpen(pos) || this.isOutOfReach(pos) || this.tickCounter - (Integer)entry.getValue() > 10;
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean placeBlock(BlockPos pos, int slot) {
        ItemStack stack = this.mc.player.getInventory().getStack(slot);
        Item item = stack.getItem();
        if (!(item instanceof BlockItem)) {
            return false;
        }
        BlockItem item2 = (BlockItem)item;
        this.lastPlacedBlock = item2.getBlock();
        this.lastPlacedHotbarSlot = slot;
        if (!InvUtils.swap((int)slot, (boolean)true)) {
            return false;
        }
        try {
            this.mc.interactionManager.interactBlock(this.mc.player, Hand.MAIN_HAND, this.getHitResult(pos));
            this.mc.player.swingHand(Hand.MAIN_HAND);
            this.playBlockSound(item2, pos);
            boolean bl = true;
            return bl;
        }
        finally {
            InvUtils.swapBack();
        }
    }

    private BlockHitResult getHitResult(BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.offset(dir);
            BlockState state = this.mc.world.getBlockState(neighbor);
            if (state.isReplaceable() || !state.getFluidState().isEmpty()) continue;
            Direction face = dir.getOpposite();
            Vec3d hitVec = Vec3d.ofCenter((Vec3i)neighbor).add((double)face.getOffsetX() * 0.5, (double)face.getOffsetY() * 0.5, (double)face.getOffsetZ() * 0.5);
            return new BlockHitResult(hitVec, face, neighbor, false);
        }
        return new BlockHitResult(Vec3d.ofCenter((Vec3i)pos), Direction.UP, pos, false);
    }

    private int findValidSlot(BlockPos pos) {
        ArrayList<Integer> validSlots = new ArrayList<Integer>();
        for (int i = 0; i < 9; ++i) {
            BlockItem item;
            Block block;
            ItemStack stack = this.mc.player.getInventory().getStack(i);
            Item item2 = stack.getItem();
            if (!(item2 instanceof BlockItem) || !this.isBlockAllowed(block = (item = (BlockItem)item2).getBlock()) || block instanceof FallingBlock || !Block.isShapeFullCube((VoxelShape)block.getDefaultState().getCollisionShape((BlockView)this.mc.world, pos))) continue;
            validSlots.add(i);
        }
        return this.pickSlot(validSlots);
    }

    private void resetScaffoldState() {
        this.scaffoldToggled = false;
        this.queuedSinglePlace = false;
        this.queuedToggle = false;
        this.scaffoldCooldown = 0;
        this.isPlatformBuilding = false;
        this.platformTriggered = false;
        this.platformWaitTimer = 0;
        this.platformPlaceDelay = 0;
        this.platformVerifyTimer = -1;
        this.platformRetryCount = 0;
        this.platformQueue.clear();
        this.platformTargets.clear();
    }

    private boolean isScaffoldActive() {
        if (this.mainMode.get() != MainMode.Scaffold || this.scaffoldMode.get() == ScaffoldMode.Disabled) {
            return false;
        }
        if (this.scaffoldMode.get() == ScaffoldMode.Toggle) {
            return this.scaffoldToggled;
        }
        if (this.scaffoldMode.get() == ScaffoldMode.Hold) {
            Keybind key = (Keybind)this.scaffoldKey.get();
            return key != null && key.isPressed();
        }
        return false;
    }

    private boolean handleScaffold() {
        boolean isPressed;
        if (this.mainMode.get() != MainMode.Scaffold || this.scaffoldMode.get() == ScaffoldMode.Disabled) {
            return false;
        }
        if (this.mc.currentScreen != null) {
            return false;
        }
        if (this.scaffoldCooldown > 0) {
            --this.scaffoldCooldown;
        }
        if (this.queuedToggle) {
            this.scaffoldToggled = !this.scaffoldToggled;
            this.info("Scaffold " + (this.scaffoldToggled ? "enabled" : "disabled") + ".", new Object[0]);
            this.queuedToggle = false;
        }
        if (this.queuedSinglePlace) {
            boolean placed = this.attemptScaffoldPlace();
            this.queuedSinglePlace = false;
            return placed;
        }
        Keybind key = (Keybind)this.scaffoldKey.get();
        boolean bl = isPressed = key != null && key.isPressed();
        if (this.scaffoldMode.get() == ScaffoldMode.Hold) {
            if (isPressed && this.scaffoldCooldown == 0 && this.attemptScaffoldPlace()) {
                this.scaffoldCooldown = (Integer)this.scaffoldDelay.get();
                return true;
            }
        } else if (this.scaffoldMode.get() == ScaffoldMode.Toggle && this.scaffoldToggled && this.scaffoldCooldown == 0 && this.attemptScaffoldPlace()) {
            this.scaffoldCooldown = (Integer)this.scaffoldDelay.get();
            return true;
        }
        return false;
    }

    private boolean attemptScaffoldPlace() {
        BlockState state;
        if (this.mc.player == null || this.mc.world == null) {
            return false;
        }
        if (((Boolean)this.requireFlying.get()).booleanValue() && !this.mc.player.isGliding()) {
            this.info("Cannot place: You are not gliding.", new Object[0]);
            return false;
        }
        int blockSlot = this.findScaffoldBlockSlot();
        if (blockSlot == -1) {
            this.info("Cannot place: No blocks found in hotbar.", new Object[0]);
            return false;
        }
        BlockPos basePos = this.mc.player.getBlockPos();
        int yOffsetBlocks = (int)Math.floor((Double)this.scaffoldYOffset.get());
        BlockPos targetPos = basePos.down(yOffsetBlocks > 0 ? yOffsetBlocks : 1);
        int lookAhead = (Integer)this.scaffoldLookAhead.get();
        if (lookAhead > 0) {
            Direction facing = this.mc.player.getHorizontalFacing();
            targetPos = targetPos.offset(facing, lookAhead);
        }
        if (!(state = this.mc.world.getBlockState(targetPos)).isReplaceable()) {
            this.info("Cannot place: Target space is already occupied.", new Object[0]);
            return false;
        }
        boolean usedAirPlace = (Boolean)this.airPlace.get();
        boolean placedSuccessfully = this.placeScaffoldBlock(targetPos, usedAirPlace);
        if (placedSuccessfully && usedAirPlace && ((Boolean)this.buildPlatform.get()).booleanValue() && !this.platformTriggered && this.isInOpenAir()) {
            this.platformTriggered = true;
            this.schedulePlatformBuild(targetPos);
        }
        return placedSuccessfully;
    }

    private void schedulePlatformBuild(BlockPos center) {
        if (this.isPlatformBuilding) {
            return;
        }
        if (this.platformWaitTimer == 0) {
            this.platformWaitTimer = (Integer)this.platformWaitTime.get() * 20;
            this.platformRetryCount = 0;
        }
        BlockPos platformCenter = center.toImmutable();
        this.platformQueue.clear();
        this.platformTargets.clear();
        for (int x = -2; x <= 2; ++x) {
            for (int z = -2; z <= 2; ++z) {
                BlockPos pos2 = platformCenter.add(x, 0, z);
                this.platformTargets.add(pos2);
                if (!this.mc.world.getBlockState(pos2).isReplaceable()) continue;
                this.platformQueue.add(pos2);
            }
        }
        this.platformQueue.sort(Comparator.comparingInt(pos -> Math.abs(pos.getX() - platformCenter.getX()) + Math.abs(pos.getZ() - platformCenter.getZ())));
        if (this.platformWaitTimer == 0) {
            this.isPlatformBuilding = true;
            this.platformPlaceDelay = 0;
            this.platformVerifyTimer = -1;
        }
    }

    private boolean isInOpenAir() {
        BlockPos pos = this.mc.player.getBlockPos();
        return this.mc.world.getBlockState(pos.north()).isAir() && this.mc.world.getBlockState(pos.south()).isAir() && this.mc.world.getBlockState(pos.east()).isAir() && this.mc.world.getBlockState(pos.west()).isAir() && this.mc.world.getBlockState(pos.up().north()).isAir() && this.mc.world.getBlockState(pos.up().south()).isAir() && this.mc.world.getBlockState(pos.up().east()).isAir() && this.mc.world.getBlockState(pos.up().west()).isAir();
    }

    private void handlePlatformBuilding() {
        if (this.platformWaitTimer > 0) {
            --this.platformWaitTimer;
            if (this.platformWaitTimer == 0) {
                this.isPlatformBuilding = true;
                this.platformPlaceDelay = 0;
                this.info("Building 5x5 platform...", new Object[0]);
            }
            return;
        }
        if (this.isPlatformBuilding) {
            if (this.platformPlaceDelay > 0) {
                --this.platformPlaceDelay;
                return;
            }
            while (!this.platformQueue.isEmpty()) {
                BlockPos nextPos = this.platformQueue.remove(0);
                if (!this.mc.world.getBlockState(nextPos).isReplaceable()) continue;
                this.placeScaffoldBlock(nextPos, false);
                this.platformPlaceDelay = 1;
                return;
            }
            if (this.platformVerifyTimer < 0) {
                this.platformVerifyTimer = 5;
                return;
            }
            if (this.platformVerifyTimer > 0) {
                --this.platformVerifyTimer;
                return;
            }
            ArrayList<BlockPos> missingBlocks = new ArrayList<BlockPos>();
            for (BlockPos pos2 : this.platformTargets) {
                if (!this.mc.world.getBlockState(pos2).isReplaceable()) continue;
                missingBlocks.add(pos2);
            }
            if (missingBlocks.isEmpty()) {
                this.info("5x5 platform complete.", new Object[0]);
                this.resetPlatformBuild();
                return;
            }
            if (this.platformRetryCount >= 3) {
                this.info("Platform build finished with " + missingBlocks.size() + " missing block(s).", new Object[0]);
                this.resetPlatformBuild();
                return;
            }
            ++this.platformRetryCount;
            this.platformQueue.addAll(missingBlocks);
            this.platformQueue.sort(Comparator.comparingInt(pos -> Math.abs(pos.getX() - this.platformTargets.get(12).getX()) + Math.abs(pos.getZ() - this.platformTargets.get(12).getZ())));
            this.platformVerifyTimer = -1;
            this.info("Platform check found " + missingBlocks.size() + " missing block(s); retrying.", new Object[0]);
        }
    }

    private void resetPlatformBuild() {
        this.isPlatformBuilding = false;
        this.platformWaitTimer = 0;
        this.platformPlaceDelay = 0;
        this.platformVerifyTimer = -1;
        this.platformRetryCount = 0;
        this.platformQueue.clear();
        this.platformTargets.clear();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean placeScaffoldBlock(BlockPos targetPos, boolean allowAirPlace) {
        BlockHitResult hitResult;
        int blockSlot = this.findScaffoldBlockSlot();
        if (blockSlot == -1) {
            return false;
        }
        BlockState state = this.mc.world.getBlockState(targetPos);
        if (!state.isReplaceable()) {
            return false;
        }
        if (allowAirPlace) {
            hitResult = new BlockHitResult(Vec3d.ofCenter((Vec3i)targetPos), Direction.UP, targetPos, false);
        } else {
            hitResult = null;
            for (Direction dir : Direction.values()) {
                BlockPos neighbor = targetPos.offset(dir);
                Direction face = dir.getOpposite();
                if (!this.mc.world.getBlockState(neighbor).isSideSolidFullSquare((BlockView)this.mc.world, neighbor, face)) continue;
                Vec3d hitVec = Vec3d.ofCenter((Vec3i)neighbor).add(Vec3d.of((Vec3i)face.getVector()).multiply(0.5));
                hitResult = new BlockHitResult(hitVec, face, neighbor, false);
                break;
            }
            if (hitResult == null) {
                return false;
            }
        }
        if (!InvUtils.swap((int)blockSlot, (boolean)((Boolean)this.scaffoldSilentSwing.get()))) {
            return false;
        }
        try {
            ItemStack stack = this.mc.player.getInventory().getStack(blockSlot);
            Item item = stack.getItem();
            if (!(item instanceof BlockItem)) {
                boolean bl = false;
                return bl;
            }
            BlockItem item2 = (BlockItem)item;
            ActionResult result = this.mc.interactionManager.interactBlock(this.mc.player, Hand.MAIN_HAND, hitResult);
            if (!result.isAccepted()) {
                boolean bl = false;
                return bl;
            }
            this.lastPlacedBlock = item2.getBlock();
            this.lastPlacedHotbarSlot = blockSlot;
            if (((Boolean)this.scaffoldSilentSwing.get()).booleanValue()) {
                this.mc.player.swingHand(Hand.MAIN_HAND);
            }
            boolean bl = true;
            return bl;
        }
        finally {
            InvUtils.swapBack();
        }
    }

    private int findScaffoldBlockSlot() {
        ArrayList<Integer> validSlots = new ArrayList<Integer>();
        for (int i = 0; i < 9; ++i) {
            BlockItem item;
            Block block;
            ItemStack stack = this.mc.player.getInventory().getStack(i);
            Item item2 = stack.getItem();
            if (!(item2 instanceof BlockItem) || !this.isBlockAllowed(block = (item = (BlockItem)item2).getBlock()) || block instanceof FallingBlock) continue;
            validSlots.add(i);
        }
        return this.pickSlot(validSlots);
    }

    private int pickSlot(List<Integer> validSlots) {
        if (validSlots.isEmpty()) {
            this.checkAndNotifyEmpty();
            return -1;
        }
        this.notifiedOutOfBlocks = false;
        if (validSlots.size() == 1) {
            return validSlots.get(0);
        }
        if (!((Boolean)this.randomizeBlocks.get()).booleanValue()) {
            return validSlots.get(0);
        }
        return validSlots.get(ThreadLocalRandom.current().nextInt(validSlots.size()));
    }

    private void handleAutoReplenish() {
        if (!((Boolean)this.autoReplenish.get()).booleanValue()) {
            return;
        }
        if (this.lastPlacedHotbarSlot == -1 || this.lastPlacedBlock == null) {
            return;
        }
        ItemStack hotbarStack = this.mc.player.getInventory().getStack(this.lastPlacedHotbarSlot);
        boolean needsReplenish = false;
        if (hotbarStack.isEmpty()) {
            needsReplenish = true;
        } else {
            BlockItem bi;
            Item item = hotbarStack.getItem();
            if (item instanceof BlockItem && (bi = (BlockItem)item).getBlock() == this.lastPlacedBlock) {
                if (hotbarStack.getCount() <= (Integer)this.replenishThreshold.get()) {
                    needsReplenish = true;
                }
            } else {
                this.lastPlacedBlock = null;
                this.lastPlacedHotbarSlot = -1;
                return;
            }
        }
        if (needsReplenish) {
            for (int i = 9; i < 36; ++i) {
                BlockItem bi;
                ItemStack invStack = this.mc.player.getInventory().getStack(i);
                Item item = invStack.getItem();
                if (!(item instanceof BlockItem) || (bi = (BlockItem)item).getBlock() != this.lastPlacedBlock) continue;
                InvUtils.move().from(i).to(this.lastPlacedHotbarSlot);
                return;
            }
        }
    }

    private void checkAndNotifyEmpty() {
        if (this.notifiedOutOfBlocks) {
            return;
        }
        boolean hasAny = false;
        for (int i = 0; i < 36; ++i) {
            BlockItem item;
            ItemStack stack = this.mc.player.getInventory().getStack(i);
            Item item2 = stack.getItem();
            if (!(item2 instanceof BlockItem) || !this.isBlockAllowed((item = (BlockItem)item2).getBlock())) continue;
            hasAny = true;
            break;
        }
        if (!hasAny) {
            this.info("Out of " + (this.listMode.get() == ListMode.Whitelist ? "whitelisted" : "usable") + " blocks!", new Object[0]);
            this.notifiedOutOfBlocks = true;
        }
    }

    private boolean isBlockAllowed(Block block) {
        if (this.listMode.get() == ListMode.Blacklist) {
            return !((List)this.blockList.get()).contains(block);
        }
        return ((List)this.blockList.get()).contains(block);
    }

    private int getDynamicDelay() {
        return (Boolean)this.fastMode.get() != false && this.isNearEdge() ? 1 : (Integer)this.placeDelay.get();
    }

    private boolean isNearEdge() {
        int pX = (int)Math.round(this.mc.player.getX());
        int pZ = (int)Math.round(this.mc.player.getZ());
        for (int x = -1; x <= 1; ++x) {
            for (int z = -1; z <= 1; ++z) {
                double dz;
                double dx;
                this.checkingPos.set(pX + x, this.groundworkLayer, pZ + z);
                if (!this.mc.world.getBlockState((BlockPos)this.checkingPos).isAir() || !((dx = (double)this.checkingPos.getX() + 0.5 - this.mc.player.getX()) * dx + (dz = (double)this.checkingPos.getZ() + 0.5 - this.mc.player.getZ()) * dz < 0.7224999999999999)) continue;
                return true;
            }
        }
        return false;
    }

    private Vec3d getMovementVector() {
        Vec3d move = Vec3d.ZERO;
        float yaw = this.mc.player.getYaw();
        if (this.mc.options.forwardKey.isPressed()) {
            move = move.add(Vec3d.fromPolar((float)0.0f, (float)yaw));
        }
        if (this.mc.options.backKey.isPressed()) {
            move = move.add(Vec3d.fromPolar((float)0.0f, (float)(yaw + 180.0f)));
        }
        if (this.mc.options.leftKey.isPressed()) {
            move = move.add(Vec3d.fromPolar((float)0.0f, (float)(yaw - 90.0f)));
        }
        if (this.mc.options.rightKey.isPressed()) {
            move = move.add(Vec3d.fromPolar((float)0.0f, (float)(yaw + 90.0f)));
        }
        return move.lengthSquared() == 0.0 ? Vec3d.ZERO : move.normalize();
    }

    private int getPlayerLayerY() {
        return BlockPos.ofFloored((double)this.mc.player.getX(), (double)this.mc.player.getY(), (double)this.mc.player.getZ()).down().getY();
    }

    private boolean isBlockOpen(BlockPos pos) {
        return pos.getY() == this.groundworkLayer && this.mc.world.getBlockState(pos).isReplaceable();
    }

    private boolean isBlockValid(BlockPos pos) {
        return this.isBlockOpen(pos) && !this.isOutOfReach(pos);
    }

    private boolean isOutOfReach(BlockPos pos) {
        double dz;
        double dx = (double)pos.getX() + 0.5 - this.mc.player.getX();
        return dx * dx + (dz = (double)pos.getZ() + 0.5 - this.mc.player.getZ()) * dz > (Double)this.reach.get() * (Double)this.reach.get();
    }

    private void renderGlowBox(Render3DEvent event, BlockPos pos) {
        Box box = new Box(pos);
        this.renderGlowLayers(event, box, (SettingColor)this.sideColor.get());
        event.renderer.box(box, (Color)this.sideColor.get(), (Color)this.lineColor.get(), (ShapeMode)this.shapeMode.get(), 0);
    }

    private void renderGlowLayers(Render3DEvent event, Box box, SettingColor color) {
        int layers = (Integer)this.glowLayers.get();
        double spread = (Double)this.glowSpread.get();
        int baseAlpha = (Integer)this.glowBaseAlpha.get();
        for (int i = layers; i >= 1; --i) {
            double expansion = spread * (double)i;
            double t = (double)(i - 1) / (double)layers;
            int layerAlpha = Math.max(4, (int)((double)baseAlpha * (1.0 - t * t)));
            event.renderer.box(box.expand(expansion), (Color)this.withAlpha(color, layerAlpha), (Color)this.withAlpha(color, 0), ShapeMode.Sides, 0);
        }
    }

    private SettingColor withAlpha(SettingColor color, int alpha) {
        return new SettingColor(color.r, color.g, color.b, Math.min(255, Math.max(0, alpha)));
    }

    private void playBlockSound(BlockItem item, BlockPos pos) {
        BlockSoundGroup sound = item.getBlock().getDefaultState().getSoundGroup();
        this.mc.world.playSound(null, (double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0f) / 2.0f, sound.getPitch() * 0.8f);
    }

    public static enum MainMode {
        Bridge,
        DoubleBridge,
        Scaffold,
        Surround;

    }

    public static enum ListMode {
        Whitelist,
        Blacklist;

    }

    public static enum ScaffoldMode {
        Disabled,
        Single,
        Hold,
        Toggle;

    }

    public static enum SurroundTarget {
        Self,
        Others;

    }
}

