/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Send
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
 *  meteordevelopment.meteorclient.utils.player.Rotations
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockState
 *  net.minecraft.block.PillarBlock
 *  net.minecraft.block.SlabBlock
 *  net.minecraft.block.StairsBlock
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.ItemStack
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket
 *  net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket$Action
 *  net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket
 *  net.minecraft.util.Hand
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.world.BlockView
 */
package com.griefkit.modules;

import com.griefkit.helpers.gooner.SwapSession;
import com.griefkit.utils.MinecraftCompat;
import com.griefkit.utils.placement.AirPlaceExecutor;
import com.griefkit.utils.placement.PlacementRotation;
import com.griefkit.utils.placement.PlacementSolver;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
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
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;

public class Ringmaster
extends Module {
    private static final String[] RARA_ROWS = {
        "####....##...####....##..",
        "##.##...##...##.##...##..",
        "##.##..#..#..##.##..#..#.",
        "#####..#..#..#####..#..#.",
        "####..######.####..######",
        "##.##.#....#.##.##.#....#",
        "##.##.#....#.##.##.#....#"
    };
    private static final int PENIS_WIDTH = 3;
    private static final int PENIS_MAX_LENGTH = 5;
    private final SettingGroup sgGeneral;
    private final SettingGroup sgPlacement;
    private final SettingGroup sgRender;
    private final Setting<ShapeType> shapeType;
    private final Setting<Integer> layers;
    private final Setting<Integer> viewLayer;
    private final Setting<Orientation> orientation;
    private final Setting<Integer> penisLength;
    private final Setting<Integer> verticalDistance;
    private final Setting<RotationPreset> rotationPreset;
    private final Setting<LayerDisplay> layerDisplay;
    private final Setting<Keybind> layerUpKey;
    private final Setting<Keybind> layerDownKey;
    private final Setting<Boolean> pauseOnShift;
    private final Setting<Boolean> autoPlace;
    private final Setting<Integer> placeDelay;
    private final Setting<Boolean> airPlace;
    private final Setting<PlacementMode> placementMode;
    private final Setting<OnMove> onMove;
    private final Setting<Boolean> silentPlace;
    private final Setting<Double> printerRange;
    private final Setting<Integer> rotationHold;
    private final Setting<Integer> replaceCooldown;
    private final Setting<Boolean> alignDirectional;
    private final Setting<Integer> replenishThreshold;
    private final Setting<List<Block>> blockPalette;
    private final Setting<Boolean> randomizeBlocks;
    private final Setting<Boolean> blueprintEnabled;
    private final Setting<SettingColor> pendingColor;
    private final Setting<SettingColor> activeColor;
    private final Setting<SettingColor> completedColor;
    private final Setting<Boolean> showCompleted;
    private final Setting<Integer> renderDistance;
    private final List<BlockPos> blueprint;
    private final Set<BlockPos> placedPositions;
    private final Map<BlockPos, Integer> layerByPos;
    private BlockPos centerPos;
    private BlockPos activeTarget;
    private int tickTimer;
    private int outOfBlocksCooldown;
    private int currentLayer;
    private int totalLayers;
    private boolean wasLayerUpPressed;
    private boolean wasLayerDownPressed;
    private boolean lock;
    private boolean own;
    private long tickCounter;
    private boolean printerAiming;
    private int printerHoldTicks;
    private final Map<BlockPos, Long> placeCooldown;

    public Ringmaster() {
        super(Categories.World, "builder", "Extruded shape builder with blueprint preview, rotation, auto\u2011placement and schematic patterns (Penis / RARA).");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgPlacement = this.settings.createGroup("Placement");
        this.sgRender = this.settings.createGroup("Blueprint Render");
        this.shapeType = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("shape-type")).description("Schematic pattern to build (Penis / RARA).")).defaultValue(ShapeType.Penis)).onChanged(v -> this.regenerateBlueprint())).build());
        this.layers = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("layers")).description("Number of layers (height when horizontal, thickness when vertical).")).defaultValue(1)).min(1).sliderMax(50).onChanged(v -> this.regenerateBlueprint())).build());
        this.viewLayer = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("view-layer")).description("Which layer to currently view and build.")).defaultValue(1)).min(1).sliderMax(50).onChanged(v -> {
            this.currentLayer = v;
            this.activeTarget = null;
        })).build());
        this.orientation = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("orientation")).description("Horizontal lays the shape flat on the ground; Vertical stands it upright in front of your view. Vertical is anchored ahead of your look direction.")).defaultValue(Orientation.Horizontal)).onChanged(v -> this.regenerateBlueprint())).build());
        this.verticalDistance = this.sgGeneral.add(new IntSetting.Builder().name("vertical-distance").description("How many blocks ahead of your view Vertical placement is anchored.").defaultValue(4).min(1).sliderMax(12).visible(() -> this.orientation.get() == Orientation.Vertical).onChanged(v -> this.regenerateBlueprint()).build());
        this.penisLength = this.sgGeneral.add(new IntSetting.Builder().name("penis-length").description("Length of the middle shaft (1-5 blocks) for the Penis pattern.").defaultValue(2).min(1).max(5).visible(() -> this.shapeType.get() == ShapeType.Penis).onChanged(v -> this.regenerateBlueprint()).build());
        this.rotationPreset = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("rotation")).description("Rotates the shape in the build plane.")).defaultValue(RotationPreset.Deg0)).onChanged(v -> this.regenerateBlueprint())).build());
        this.layerDisplay = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("layer-display")).description("Show only the active layer or all layers simultaneously.")).defaultValue(LayerDisplay.Single)).build());
        this.layerUpKey = this.sgGeneral.add((Setting)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)new KeybindSetting.Builder().name("layer-up")).description("Keybind to advance to the next layer.")).defaultValue(Keybind.none())).visible(() -> this.layerDisplay.get() == LayerDisplay.Single)).build());
        this.layerDownKey = this.sgGeneral.add((Setting)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)new KeybindSetting.Builder().name("layer-down")).description("Keybind to go back to the previous layer.")).defaultValue(Keybind.none())).visible(() -> this.layerDisplay.get() == LayerDisplay.Single)).build());
        this.pauseOnShift = this.sgPlacement.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pause-on-shift")).description("Temporarily pause placement while sneaking.")).defaultValue(true)).build());
        this.autoPlace = this.sgPlacement.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-place")).description("Automatically place blocks as you approach them.")).defaultValue(true)).build());
        this.placeDelay = this.sgPlacement.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("place-delay")).description("Ticks between each placement action.")).defaultValue(2)).min(0).sliderMax(10).visible(() -> this.autoPlace.get())).build());
        this.airPlace = this.sgPlacement.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("air-place")).description("Use off\u2011hand exploit to place blocks in mid\u2011air.")).defaultValue(true)).visible(() -> this.autoPlace.get())).build());
        this.placementMode = this.sgPlacement.add(new EnumSetting.Builder<PlacementMode>()
            .name("placement-mode")
            .description("OpenBep Printer placement method. Auto: real face when possible, else air-place. AirPlace: always air-place. Legit: only against real faces.")
            .defaultValue(PlacementMode.Auto)
            .build());
        this.onMove = this.sgPlacement.add(new EnumSetting.Builder<OnMove>()
            .name("on-move")
            .description("Free: keep building while you move. Pause: stop placing while moving. Sync: keep placing while moving.")
            .defaultValue(OnMove.Free)
            .build());
        this.silentPlace = this.sgPlacement.add(new BoolSetting.Builder()
            .name("silent-place")
            .description("Spoof the server hotbar slot and keep aim silent, so the visible slot and camera never move.")
            .defaultValue(true)
            .build());
        this.printerRange = this.sgPlacement.add(new DoubleSetting.Builder()
            .name("range")
            .description("Maximum placement distance from your eyes. Keep at or below 4.5 to satisfy Grim's reach check.")
            .defaultValue(4.5)
            .min(1.0)
            .max(6.0)
            .sliderMax(6.0)
            .build());
        this.rotationHold = this.sgPlacement.add(new IntSetting.Builder()
            .name("rotation-hold")
            .description("Ticks to keep aiming at a block after placing it.")
            .defaultValue(2)
            .min(0)
            .max(10)
            .build());
        this.replaceCooldown = this.sgPlacement.add(new IntSetting.Builder()
            .name("replace-cooldown")
            .description("Ticks before a placed position is re-checked.")
            .defaultValue(20)
            .min(1)
            .max(100)
            .build());
        this.alignDirectional = this.sgPlacement.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("align-directional")).description("Rotate player towards centre when placing stairs/slabs/logs.")).defaultValue(true)).visible(() -> this.autoPlace.get())).build());
        this.replenishThreshold = this.sgPlacement.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("replenish-threshold")).description("Auto\u2011refill hotbar slot when stack drops below this count.")).defaultValue(5)).min(1).sliderMax(63).build());
        this.blockPalette = this.sgPlacement.add((Setting)((BlockListSetting.Builder)((BlockListSetting.Builder)new BlockListSetting.Builder().name("block-palette")).description("Blocks to use (in order or randomly). Empty = use held item.")).build());
        this.randomizeBlocks = this.sgPlacement.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("randomize-blocks")).description("Pick blocks randomly from the palette instead of sequentially.")).defaultValue(false)).visible(() -> ((List)this.blockPalette.get()).size() >= 2)).build());
        this.blueprintEnabled = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("blueprint")).description("Render the blueprint preview.")).defaultValue(true)).build());
        this.pendingColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("pending-color")).description("Colour for blocks awaiting placement.")).defaultValue(new SettingColor(0, 255, 255, 100)).build());
        this.activeColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("active-color")).description("Colour for the block currently targeted.")).defaultValue(new SettingColor(255, 255, 0, 150)).build());
        this.completedColor = this.sgRender.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("completed-color")).description("Colour for already placed blocks.")).defaultValue(new SettingColor(0, 255, 0, 40)).build());
        this.showCompleted = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("show-completed")).description("Keep placed blocks visible in the blueprint render.")).defaultValue(true)).build());
        this.renderDistance = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("render-distance")).description("Maximum distance (blocks) to render blueprint blocks.")).defaultValue(64)).min(16).sliderMax(256).build());
        this.blueprint = new ArrayList<BlockPos>();
        this.placedPositions = new HashSet<BlockPos>();
        this.layerByPos = new HashMap<BlockPos, Integer>();
        this.activeTarget = null;
        this.tickTimer = 0;
        this.outOfBlocksCooldown = 0;
        this.currentLayer = 1;
        this.totalLayers = 1;
        this.wasLayerUpPressed = false;
        this.wasLayerDownPressed = false;
        this.lock = false;
        this.own = false;
        this.tickCounter = 0L;
        this.printerAiming = false;
        this.printerHoldTicks = 0;
        this.placeCooldown = new HashMap<BlockPos, Long>();
    }

    public void onActivate() {
        this.centerPos = this.mc.player.getBlockPos();
        this.currentLayer = (Integer)this.viewLayer.get();
        this.placedPositions.clear();
        this.generateBlueprint();
        this.sortBlueprint();
        this.verifyBlueprint();
        this.outOfBlocksCooldown = 0;
        this.lock = false;
        this.own = false;
        this.tickCounter = 0L;
        this.printerAiming = false;
        this.printerHoldTicks = 0;
        this.placeCooldown.clear();
        if (PlacementRotation.isAiming()) {
            PlacementRotation.release();
        }
    }

    public void onDeactivate() {
        if (this.printerAiming || PlacementRotation.isAiming()) {
            PlacementRotation.release();
        }
        this.printerAiming = false;
        this.printerHoldTicks = 0;
        this.placeCooldown.clear();
        this.blueprint.clear();
        this.placedPositions.clear();
        this.activeTarget = null;
        this.lock = false;
        this.own = false;
    }

    private void regenerateBlueprint() {
        if (this.mc.player == null || this.mc.world == null || this.centerPos == null) {
            return;
        }
        this.placedPositions.clear();
        this.placeCooldown.clear();
        this.generateBlueprint();
        this.sortBlueprint();
        this.verifyBlueprint();
        this.activeTarget = null;
        this.tickTimer = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        ++this.tickCounter;
        if (this.advancePrinterRotationHold()) {
            return;
        }
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        if (((Boolean)this.pauseOnShift.get()).booleanValue() && this.mc.player.isSneaking()) {
            this.activeTarget = null;
            this.tickTimer = 0;
            return;
        }
        if (this.layerDisplay.get() == LayerDisplay.Single) {
            this.handleLayerKeys();
        } else if (this.currentLayer != (Integer)this.viewLayer.get()) {
            this.currentLayer = (Integer)this.viewLayer.get();
            this.activeTarget = null;
        }
        if (this.outOfBlocksCooldown > 0) {
            --this.outOfBlocksCooldown;
        }
        if (this.blueprint.isEmpty()) {
            this.info("Blueprint complete! Disabling Ringmaster.", new Object[0]);
            this.toggle();
            return;
        }
        this.verifyBlueprint();
        if (this.placedPositions.size() >= this.blueprint.size()) {
            this.info("Blueprint complete! Disabling Ringmaster.", new Object[0]);
            this.toggle();
            return;
        }
        this.handleManualMode();
    }

    private void handleLayerKeys() {
        boolean up = ((Keybind)this.layerUpKey.get()).isPressed();
        if (up && !this.wasLayerUpPressed && this.currentLayer < this.totalLayers) {
            ++this.currentLayer;
            this.viewLayer.set(this.currentLayer);
            this.activeTarget = null;
            this.info("Layer " + this.currentLayer + " / " + this.totalLayers, new Object[0]);
        }
        this.wasLayerUpPressed = up;
        boolean down = ((Keybind)this.layerDownKey.get()).isPressed();
        if (down && !this.wasLayerDownPressed && this.currentLayer > 1) {
            --this.currentLayer;
            this.viewLayer.set(this.currentLayer);
            this.activeTarget = null;
            this.info("Layer " + this.currentLayer + " / " + this.totalLayers, new Object[0]);
        }
        this.wasLayerDownPressed = down;
    }

    private void handleManualMode() {
        if (!((Boolean)this.autoPlace.get()).booleanValue()) {
            this.activeTarget = null;
            this.tickTimer = 0;
            return;
        }
        if (this.onMove.get() == OnMove.Pause && this.hasMovementInput()) {
            this.activeTarget = null;
            this.tickTimer = 0;
            return;
        }
        boolean singleLayer = this.layerDisplay.get() == LayerDisplay.Single;
        BlockPos nearest = this.findNearestTargetOnLayer(this.currentLayer, singleLayer);
        if (nearest != null) {
            double dist = this.mc.player.getBlockPos().getSquaredDistance((Vec3i)nearest);
            double maxDist = (Boolean)this.airPlace.get() != false ? 25.0 : 6.0;
            if (dist <= maxDist) {
                this.activeTarget = nearest;
                ++this.tickTimer;
                if (this.tickTimer >= (Integer)this.placeDelay.get()) {
                    this.tickTimer = 0;
                    this.attemptPlace(nearest);
                }
                return;
            }
        } else {
            boolean remaining = false;
            for (BlockPos pos : this.blueprint) {
                if (this.placedPositions.contains(pos)) continue;
                if (singleLayer && this.layerByPos.getOrDefault(pos, 1) != this.currentLayer) continue;
                remaining = true;
                break;
            }
            if (!remaining) {
                if (singleLayer && this.currentLayer < this.totalLayers) {
                    this.info("Layer " + this.currentLayer + " complete! Press Layer Up to continue.", new Object[0]);
                } else {
                    this.info("Final layer complete! Disabling Builder.", new Object[0]);
                    this.toggle();
                    return;
                }
            }
        }
        this.activeTarget = null;
        this.tickTimer = 0;
    }

    private boolean advancePrinterRotationHold() {
        if (!this.printerAiming) {
            return false;
        }
        if (this.printerHoldTicks > 0) {
            --this.printerHoldTicks;
            PlacementRotation.keepAim();
            return true;
        }
        PlacementRotation.release();
        this.printerAiming = false;
        this.activeTarget = null;
        return true;
    }

    private BlockPos findNearestTargetOnLayer(int layer, boolean singleLayer) {
        BlockPos nearest = null;
        double closestDist = Double.MAX_VALUE;
        for (BlockPos pos : this.blueprint) {
            if (this.placedPositions.contains(pos)) continue;
            if (singleLayer && this.layerByPos.getOrDefault(pos, 1) != layer) continue;
            Long cooldownUntil = this.placeCooldown.get(pos);
            if (cooldownUntil != null && cooldownUntil.longValue() > this.tickCounter) continue;
            double dist = this.mc.player.getBlockPos().getSquaredDistance((Vec3i)pos);
            if (!(dist < closestDist)) continue;
            closestDist = dist;
            nearest = pos;
        }
        return nearest;
    }

    private boolean attemptPlace(BlockPos target) {
        if (this.mc.player == null || this.mc.world == null || this.mc.interactionManager == null) {
            return false;
        }

        // OpenBep Printer material selection: pick a valid hotbar stack without
        // disturbing the visible slot when silent-place is enabled.
        int slot = this.ensureHotbarMaterial();
        if (slot == -1) {
            return false;
        }
        ItemStack stack = this.mc.player.getInventory().getStack(slot);
        if (!(stack.getItem() instanceof BlockItem)) {
            return false;
        }
        BlockItem blockItem = (BlockItem)stack.getItem();
        BlockState desired = blockItem.getBlock().getDefaultState();

        boolean allowAir = this.placementMode.get() == PlacementMode.AirPlace
            || this.placementMode.get() == PlacementMode.Auto && ((Boolean)this.airPlace.get()).booleanValue();
        boolean allowFace = this.placementMode.get() != PlacementMode.AirPlace;
        double reach = this.placementReach();

        PlacementSolver.Solution solution = null;
        if (allowAir) {
            solution = PlacementSolver.solveAnyRotation(target, desired, stack, reach);
        }
        if (solution == null && !this.rotationUnsafe()) {
            boolean lattice = this.onMove.get() == OnMove.Free && this.hasMovementInput();
            solution = lattice
                ? PlacementSolver.solveMoving(
                    target, desired, stack, reach, allowFace, allowAir, this.mc.player.isSprinting(), this.slowedInput()
                )
                : PlacementSolver.solve(target, desired, stack, reach, allowFace, allowAir);
        }
        if (solution == null) {
            this.placeCooldown.put(target.toImmutable(), this.tickCounter + 20L);
            return false;
        }

        if (!solution.anyRotation()) {
            PlacementRotation.aim(solution.yaw(), solution.pitch());
            if (PlacementRotation.isAiming()) {
                this.printerAiming = true;
            }
        }

        PlacementSolver.Solution prepared = PlacementSolver.prepareSent(solution, target, desired, stack, reach);
        if (prepared == null) {
            this.releasePrinterAim();
            this.placeCooldown.put(target.toImmutable(), this.tickCounter + 4L);
            return false;
        }

        int selected = MinecraftCompat.selectedSlot(this.mc.player.getInventory());
        boolean silent = ((Boolean)this.silentPlace.get()).booleanValue();
        if (!silent && slot != selected) {
            this.mc.player.getInventory().setSelectedSlot(slot);
            this.tryReplenish();
        }

        boolean dispatched;
        SwapSession session = null;
        try {
            if (silent && slot != selected) {
                session = SwapSession.begin(slot);
            }
            dispatched = AirPlaceExecutor.place(prepared.hit(), target, prepared.hand(), prepared.predicted(), stack);
        } finally {
            if (session != null) {
                session.end();
            }
        }

        if (!dispatched) {
            this.releasePrinterAim();
            this.placeCooldown.put(target.toImmutable(), this.tickCounter + 4L);
            return false;
        }

        this.placeCooldown.put(target.toImmutable(), this.tickCounter + (long)((Integer)this.replaceCooldown.get()).intValue());
        if (this.printerAiming) {
            int hold = ((Integer)this.rotationHold.get()).intValue();
            if (hold > 0) {
                this.printerHoldTicks = hold;
                return true;
            }
            this.releasePrinterAim();
        }
        return true;
    }

    private void releasePrinterAim() {
        if (this.printerAiming || PlacementRotation.isAiming()) {
            PlacementRotation.release();
        }
        this.printerAiming = false;
        this.printerHoldTicks = 0;
    }

    private double placementReach() {
        double requested = ((Double)this.printerRange.get()).doubleValue();
        double attribute = this.mc.player.getBlockInteractionRange();
        return Double.isFinite(requested) && Double.isFinite(attribute)
            ? Math.max(0.0, Math.min(requested, attribute))
            : 0.0;
    }

    private int ensureHotbarMaterial() {
        if (this.mc.player == null || this.mc.world == null) {
            return -1;
        }
        ArrayList<Integer> validSlots = new ArrayList<Integer>();
        for (int i = 0; i < 9; ++i) {
            if (this.isValidBlock(this.mc.player.getInventory().getStack(i))) {
                validSlots.add(i);
            }
        }
        if (!validSlots.isEmpty()) {
            if (((Boolean)this.randomizeBlocks.get()).booleanValue() && validSlots.size() > 1) {
                return ((Integer)validSlots.get(this.mc.world.getRandom().nextInt(validSlots.size()))).intValue();
            }
            return ((Integer)validSlots.get(0)).intValue();
        }
        if (!this.mc.player.getAbilities().creativeMode) {
            for (int i = 9; i < 36; ++i) {
                ItemStack stack = this.mc.player.getInventory().getStack(i);
                if (!this.isValidBlock(stack)) continue;
                int hotbarSlot = -1;
                for (int j = 0; j < 9; ++j) {
                    if (!this.mc.player.getInventory().getStack(j).isEmpty()) continue;
                    hotbarSlot = j;
                    break;
                }
                if (hotbarSlot == -1) {
                    hotbarSlot = MinecraftCompat.selectedSlot(this.mc.player.getInventory());
                }
                InvUtils.move().from(i).toHotbar(hotbarSlot);
                return -1;
            }
        }
        if (this.outOfBlocksCooldown == 0) {
            this.warning("Out of blocks! Restock to resume.", new Object[0]);
            this.outOfBlocksCooldown = 100;
        }
        this.activeTarget = null;
        this.tickTimer = 0;
        return -1;
    }

    private boolean hasMovementInput() {
        return this.mc.options.forwardKey.isPressed()
            || this.mc.options.backKey.isPressed()
            || this.mc.options.leftKey.isPressed()
            || this.mc.options.rightKey.isPressed();
    }

    private boolean slowedInput() {
        return this.mc.player.isUsingItem() || this.mc.player.shouldSlowDown();
    }

    private boolean rotationUnsafe() {
        if (this.mc.player.isGliding()
            || this.mc.player.isSwimming()
            || this.mc.player.isUsingRiptide()
            || this.mc.player.hasVehicle()) {
            return true;
        }
        if (this.mc.player.isSprinting() && this.mc.player.isOnGround() && this.mc.options.jumpKey.isPressed()) {
            return true;
        }
        return this.onMove.get() == OnMove.Pause && this.hasMovementInput();
    }

    @EventHandler
    private void onPacket(PacketEvent.Send event) {
        if (this.lock && !this.own && event.packet instanceof PlayerInteractBlockC2SPacket) {
            event.cancel();
        }
    }

    private boolean isValidBlock(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem)) {
            return false;
        }
        if (((List)this.blockPalette.get()).isEmpty()) {
            return true;
        }
        return ((List)this.blockPalette.get()).contains(((BlockItem)stack.getItem()).getBlock());
    }

    private boolean selectBlockFromPalette() {
        int i;
        if (this.mc.player == null) {
            return false;
        }
        ItemStack mainHand = this.mc.player.getMainHandStack();
        if (this.isValidBlock(mainHand)) {
            this.tryReplenish();
            return true;
        }
        ArrayList<Integer> validSlots = new ArrayList<Integer>();
        for (i = 0; i < 9; ++i) {
            if (!this.isValidBlock(this.mc.player.getInventory().getStack(i))) continue;
            validSlots.add(i);
        }
        if (!validSlots.isEmpty()) {
            if (((Boolean)this.randomizeBlocks.get()).booleanValue() && validSlots.size() > 1) {
                int idx = this.mc.world.getRandom().nextInt(validSlots.size());
                this.mc.player.getInventory().setSelectedSlot(((Integer)validSlots.get(idx)).intValue());
            } else {
                this.mc.player.getInventory().setSelectedSlot(((Integer)validSlots.get(0)).intValue());
            }
            this.tryReplenish();
            return true;
        }
        if (!this.mc.player.getAbilities().creativeMode) {
            for (i = 9; i < 36; ++i) {
                ItemStack stack = this.mc.player.getInventory().getStack(i);
                if (!this.isValidBlock(stack)) continue;
                int hotbarSlot = -1;
                for (int j = 0; j < 9; ++j) {
                    if (!this.mc.player.getInventory().getStack(j).isEmpty()) continue;
                    hotbarSlot = j;
                    break;
                }
                if (hotbarSlot == -1) {
                    hotbarSlot = MinecraftCompat.selectedSlot(this.mc.player.getInventory());
                }
                InvUtils.move().from(i).toHotbar(hotbarSlot);
                this.mc.player.getInventory().setSelectedSlot(hotbarSlot);
                return false;
            }
        }
        if (this.outOfBlocksCooldown == 0) {
            this.warning("Out of blocks! Restock to resume.", new Object[0]);
            this.outOfBlocksCooldown = 100;
        }
        this.activeTarget = null;
        this.tickTimer = 0;
        return false;
    }

    private void tryReplenish() {
        if (this.mc.player == null) {
            return;
        }
        ItemStack mainHand = this.mc.player.getMainHandStack();
        if (mainHand.getItem() instanceof BlockItem && mainHand.getCount() <= (Integer)this.replenishThreshold.get() && mainHand.getCount() < mainHand.getMaxCount()) {
            int targetSlot = MinecraftCompat.selectedSlot(this.mc.player.getInventory());
            for (int i = 9; i < 36; ++i) {
                ItemStack invStack = this.mc.player.getInventory().getStack(i);
                if (invStack.isEmpty() || !ItemStack.areItemsEqual((ItemStack)mainHand, (ItemStack)invStack)) continue;
                InvUtils.move().from(i).toHotbar(targetSlot);
                return;
            }
            if (this.outOfBlocksCooldown == 0) {
                this.warning("Low on blocks \u2013 restock soon.", new Object[0]);
                this.outOfBlocksCooldown = 100;
            }
        }
    }

    private boolean isDirectionalBlock(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem)) {
            return false;
        }
        Block block = ((BlockItem)stack.getItem()).getBlock();
        return block instanceof StairsBlock || block instanceof SlabBlock || block instanceof PillarBlock;
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (!((Boolean)this.blueprintEnabled.get()).booleanValue()) {
            return;
        }
        BlockPos playerPos = this.mc.player.getBlockPos();
        int renderDistSq = (Integer)this.renderDistance.get() * (Integer)this.renderDistance.get();
        boolean showAll = this.layerDisplay.get() == LayerDisplay.All;
        for (BlockPos pos : this.blueprint) {
            if (!showAll && this.layerByPos.getOrDefault(pos, 1) != this.currentLayer) continue;
            if (pos.getSquaredDistance((Vec3i)playerPos) > (double)renderDistSq) continue;
            Color color;
            if (this.placedPositions.contains(pos)) {
                if (!((Boolean)this.showCompleted.get()).booleanValue()) continue;
                color = (Color)this.completedColor.get();
            } else {
                color = pos.equals((Object)this.activeTarget) ? (Color)this.activeColor.get() : (Color)this.pendingColor.get();
            }
            event.renderer.box(pos, color, color, ShapeMode.Both, 0);
        }
    }

    private void addBlueprintBlock(BlockPos pos, int layer) {
        if (this.layerByPos.putIfAbsent(pos, layer) == null) {
            this.blueprint.add(pos);
        }
    }

    private void generateBlueprint() {
        this.blueprint.clear();
        this.layerByPos.clear();
        this.placedPositions.clear();
        this.totalLayers = Math.max(1, (Integer)this.layers.get());
        this.currentLayer = Math.max(1, Math.min(this.currentLayer, this.totalLayers));
        if ((Integer)this.viewLayer.get() != this.currentLayer) {
            this.viewLayer.set(this.currentLayer);
        }
        if (this.mc.player == null || this.mc.world == null || this.centerPos == null) {
            return;
        }
        this.generatePatternBlueprint();
    }

    private void generatePatternBlueprint() {
        String[] rows;
        if (this.shapeType.get() == ShapeType.Penis) {
            int shaft = Math.max(1, Math.min(PENIS_MAX_LENGTH, (Integer)this.penisLength.get()));
            rows = new String[shaft + 1];
            for (int i = 0; i < shaft; ++i) {
                rows[i] = ".#.";
            }
            rows[shaft] = "#.#";
        } else {
            rows = RARA_ROWS;
        }
        int height = rows.length;
        int width = PENIS_WIDTH;
        for (String row : rows) {
            width = Math.max(width, row.length());
        }
        double rotRad = ((RotationPreset)((Object)this.rotationPreset.get())).radians();
        double cos = Math.cos(rotRad);
        double sin = Math.sin(rotRad);
        List<int[]> cells = new ArrayList<int[]>();
        Set<Long> seen = new HashSet<Long>();
        int minU = Integer.MAX_VALUE;
        int maxU = Integer.MIN_VALUE;
        int minV = Integer.MAX_VALUE;
        for (int rowIndex = 0; rowIndex < height; ++rowIndex) {
            String row = rows[rowIndex];
            for (int col = 0; col < row.length(); ++col) {
                if (row.charAt(col) != '#') continue;
                double u0 = (double)col - ((double)width - 1.0) / 2.0;
                double v0 = (double)(height - 1 - rowIndex) - ((double)height - 1.0) / 2.0;
                int u = (int)Math.round(u0 * cos - v0 * sin);
                int v = (int)Math.round(u0 * sin + v0 * cos);
                long key = ((long)u << 32) ^ (v & 0xFFFFFFFFL);
                if (!seen.add(key)) continue;
                cells.add(new int[]{u, v});
                minU = Math.min(minU, u);
                maxU = Math.max(maxU, u);
                minV = Math.min(minV, v);
            }
        }
        if (cells.isEmpty()) {
            return;
        }
        int shiftU = -(int)Math.round((double)(minU + maxU) / 2.0);
        int shiftV = -minV;
        boolean isVertical = this.orientation.get() == Orientation.Vertical;
        Direction facing = this.mc.player.getHorizontalFacing();
        Direction right = facing.rotateYClockwise();
        int fx = facing.getOffsetX();
        int fz = facing.getOffsetZ();
        int rxAxis = right.getOffsetX();
        int rzAxis = right.getOffsetZ();
        BlockPos anchor = isVertical ? this.centerPos.offset(facing, (Integer)this.verticalDistance.get()) : this.centerPos;
        for (int[] cell : cells) {
            int u = cell[0] + shiftU;
            int v = cell[1] + shiftV;
            for (int layer = 0; layer < this.totalLayers; ++layer) {
                int wx;
                int wz;
                int wy;
                if (isVertical) {
                    wx = anchor.getX() + rxAxis * u + fx * layer;
                    wz = anchor.getZ() + rzAxis * u + fz * layer;
                    wy = this.centerPos.getY() + v;
                } else {
                    wx = this.centerPos.getX() + rxAxis * u + fx * v;
                    wz = this.centerPos.getZ() + rzAxis * u + fz * v;
                    wy = this.centerPos.getY() + layer;
                }
                this.addBlueprintBlock(new BlockPos(wx, wy, wz), layer + 1);
            }
        }
    }

    private void sortBlueprint() {
        this.blueprint.sort(Comparator.comparingDouble(p -> p.getSquaredDistance((Vec3i)this.centerPos)));
    }

    private void verifyBlueprint() {
        this.placedPositions.clear();
        for (BlockPos pos : this.blueprint) {
            BlockState state = this.mc.world.getBlockState(pos);
            if (state.isReplaceable()) continue;
            this.placedPositions.add(pos);
        }
    }

    private static enum ShapeType {
        Penis,
        RARA;

    }

    private static enum Orientation {
        Horizontal,
        Vertical;

    }

    private static enum RotationPreset {
        Deg0(0),
        Deg45(45),
        Deg90(90),
        Deg135(135),
        Deg180(180),
        Deg225(225),
        Deg270(270),
        Deg315(315);

        final int degrees;

        private RotationPreset(int deg) {
            this.degrees = deg;
        }

        double radians() {
            return Math.toRadians(this.degrees);
        }

        public String toString() {
            return Integer.toString(this.degrees);
        }
    }

    private static enum LayerDisplay {
        Single,
        All;

    }

    private static enum PlacementMode {
        Auto,
        AirPlace,
        Legit;

    }

    private static enum OnMove {
        Free,
        Pause,
        Sync;

    }
}

