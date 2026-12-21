/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.game.GameLeftEvent
 *  meteordevelopment.meteorclient.events.render.Render3DEvent
 *  meteordevelopment.meteorclient.events.world.BlockUpdateEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.renderer.ShapeMode
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.ColorSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.ItemListSetting$Builder
 *  meteordevelopment.meteorclient.settings.KeybindSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.utils.misc.Keybind
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.block.BedBlock
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockState
 *  net.minecraft.block.Blocks
 *  net.minecraft.block.ChestBlock
 *  net.minecraft.block.ShulkerBoxBlock
 *  net.minecraft.block.enums.BedPart
 *  net.minecraft.block.enums.ChestType
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.decoration.GlowItemFrameEntity
 *  net.minecraft.entity.decoration.ItemFrameEntity
 *  net.minecraft.entity.vehicle.ChestMinecartEntity
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.sound.SoundEvents
 *  net.minecraft.state.property.Property
 *  net.minecraft.util.DyeColor
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.BlockPos$Mutable
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.ChunkPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Position
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.world.World
 *  net.minecraft.world.chunk.ChunkSection
 *  net.minecraft.world.chunk.ChunkStatus
 *  net.minecraft.world.chunk.WorldChunk
 */
package com.griefkit.modules;

import com.griefkit.GriefKit;
import com.griefkit.render.RenderCompat;
import com.griefkit.utils.MinecraftCompat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.BlockUpdateEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.ItemListSetting;
import meteordevelopment.meteorclient.settings.KeybindSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.ChestType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.GlowItemFrameEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Property;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;

public class Raidar
extends Module {
    private static final int CHUNK_SCAN_LIMIT_PER_TICK = 64;
    private static final int CLEANUP_INTERVAL_TICKS = 60;
    private final SettingGroup sgGeneral;
    private final SettingGroup sgStorage;
    private final SettingGroup sgObsidian;
    private final SettingGroup sgUtility;
    private final SettingGroup sgDecorative;
    private final SettingGroup sgRender;
    private final SettingGroup sgBeam;
    private final Setting<Integer> range;
    private final Setting<YFilterMode> yFilterMode;
    private final Setting<Integer> minY;
    private final Setting<Integer> maxY;
    private final Setting<Keybind> clearBeamsKey;
    private final Setting<Boolean> notification;
    private final Setting<List<Item>> customItems;
    private final Setting<Boolean> scanChests;
    private final Setting<SettingColor> chestColor;
    private final Setting<Boolean> scanBarrels;
    private final Setting<SettingColor> barrelColor;
    private final Setting<Boolean> scanShulkers;
    private final Setting<SettingColor> shulkerColor;
    private final Setting<Boolean> scanEnderChests;
    private final Setting<SettingColor> enderColor;
    private final Setting<Boolean> scanChestMinecarts;
    private final Setting<SettingColor> chestMinecartColor;
    private final Setting<Integer> stackedMinecartThreshold;
    private final Setting<SettingColor> stackedMinecartColor;
    private final Setting<Boolean> scanObsidian;
    private final Setting<SettingColor> obsidianColor;
    private final Setting<Integer> maxObsidianCluster;
    private final Setting<Boolean> scanUtility;
    private final Setting<SettingColor> utilityColor;
    private final Setting<Boolean> scanDecorative;
    private final Setting<SettingColor> decorativeColor;
    private final Setting<Boolean> scanItemFramesSetting;
    private final Setting<SettingColor> itemFrameColor;
    private final Setting<Boolean> scanBeds;
    private final Setting<Integer> bedFillAlpha;
    private final Setting<ShapeMode> shapeMode;
    private final Setting<HighlightStyle> highlightStyle;
    private final Setting<Integer> glowLayers;
    private final Setting<Double> glowSpread;
    private final Setting<Integer> glowBaseAlpha;
    private final Setting<Integer> spectralLineAlpha;
    private final Setting<Integer> spectralFillAlpha;
    private final Setting<Double> spectralExpand;
    private final Setting<Double> pulseSpeed;
    private final Setting<Integer> pulseMinAlpha;
    private final Setting<Integer> pulseMaxAlpha;
    private final Setting<Integer> minChestsForBeam;
    private final Setting<Integer> minBarrelsForBeam;
    private final Setting<Integer> minShulkersForBeam;
    private final Setting<Integer> minEnderChestsForBeam;
    private final Setting<Integer> minObsidianForBeam;
    private final Setting<Boolean> mergeBeams;
    private final Setting<Double> mergeDistance;
    private final Setting<BeamStyle> beamStyle;
    private final Setting<Integer> beamWidth;
    private final Setting<Double> guardianRadius;
    private final Setting<Integer> guardianStrands;
    private final Setting<Double> guardianSpinSpeed;
    private final Map<BlockPos, StashType> stashes;
    private final Map<BlockPos, StashCluster> stashClusterMap;
    private final Set<ChunkPos> scannedChunks;
    private final Set<ChunkPos> dirtyChunks;
    private final Map<UUID, StackedState> knownStackedMinecarts;
    private final Map<Vec3d, ItemFrameEntity> itemFrameEntities;
    private final Map<Vec3d, GlowItemFrameEntity> glowItemFrameEntities;
    private final Set<Vec3d> notifiedItemFrames;
    private final Map<BlockPos, DyeColor> bedPositions;
    private boolean stashesDirty;
    private boolean beamsHidden;
    private int cleanupTimer;

    public Raidar() {
        super(Categories.Render, "raidar", "Finds and highlights stashes with advanced scanning, custom Y limits, beam thresholds, minecarts, frames, and beds.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgStorage = this.settings.createGroup("Storage");
        this.sgObsidian = this.settings.createGroup("Obsidian");
        this.sgUtility = this.settings.createGroup("Utility");
        this.sgDecorative = this.settings.createGroup("Decorative");
        this.sgRender = this.settings.createGroup("Render");
        this.sgBeam = this.settings.createGroup("Beam");
        this.range = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("range")).description("Scan range in blocks.")).defaultValue(128)).min(16).max(256).sliderMax(128).build());
        this.yFilterMode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("y-filter-mode")).description("Filter which Y levels are scanned.")).defaultValue(YFilterMode.NONE)).build());
        this.minY = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-y")).description("Minimum Y level to scan.")).defaultValue(-64)).sliderMin(-64).sliderMax(320).visible(() -> this.yFilterMode.get() == YFilterMode.ABOVE_Y || this.yFilterMode.get() == YFilterMode.BETWEEN)).build());
        this.maxY = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-y")).description("Maximum Y level to scan.")).defaultValue(320)).sliderMin(-64).sliderMax(320).visible(() -> this.yFilterMode.get() == YFilterMode.BELOW_Y || this.yFilterMode.get() == YFilterMode.BETWEEN)).build());
        this.clearBeamsKey = this.sgGeneral.add((Setting)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)new KeybindSetting.Builder().name("clear-beams")).description("Toggles rendering of beams on and off.")).defaultValue(Keybind.none())).action(this::toggleBeams).build());
        this.notification = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("notification")).description("Send chat messages and play sound when entities/stacked minecarts are found.")).defaultValue(true)).build());
        this.customItems = this.sgGeneral.add((Setting)((ItemListSetting.Builder)((ItemListSetting.Builder)((ItemListSetting.Builder)new ItemListSetting.Builder().name("custom-items")).description("Additional items to highlight in item frames.")).defaultValue(List.of(Items.ENCHANTED_GOLDEN_APPLE, Items.ELYTRA))).build());
        this.scanChests = this.sgStorage.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("chests")).description("Scan for standard and trapped chests.")).defaultValue(true)).build());
        this.chestColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("chest-color")).defaultValue(new SettingColor(255, 215, 0, 255)).visible(() -> this.scanChests.get())).build());
        this.scanBarrels = this.sgStorage.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("barrels")).description("Scan for barrels.")).defaultValue(true)).build());
        this.barrelColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("barrel-color")).defaultValue(new SettingColor(139, 69, 19, 255)).visible(() -> this.scanBarrels.get())).build());
        this.scanShulkers = this.sgStorage.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("shulkers")).description("Scan for shulker boxes.")).defaultValue(true)).build());
        this.shulkerColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("shulker-color")).defaultValue(new SettingColor(160, 32, 240, 255)).visible(() -> this.scanShulkers.get())).build());
        this.scanEnderChests = this.sgStorage.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("ender-chests")).description("Scan for ender chests.")).defaultValue(true)).build());
        this.enderColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("ender-color")).defaultValue(new SettingColor(75, 0, 130, 255)).visible(() -> this.scanEnderChests.get())).build());
        this.scanChestMinecarts = this.sgStorage.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("chest-minecarts")).description("Detect chest minecarts.")).defaultValue(true)).build());
        this.chestMinecartColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("chest-minecart-color")).defaultValue(new SettingColor(255, 180, 0, 200)).visible(() -> this.scanChestMinecarts.get())).build());
        this.stackedMinecartThreshold = this.sgStorage.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("stacked-threshold")).description("How many minecarts at the same position count as 'stacked' and trigger immediate attention.")).defaultValue(2)).min(2).max(10).sliderRange(2, 5).visible(() -> this.scanChestMinecarts.get())).build());
        this.stackedMinecartColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("stacked-minecart-color")).description("Highlight color for stacked chest minecarts.")).defaultValue(new SettingColor(255, 0, 255, 255)).visible(() -> this.scanChestMinecarts.get())).build());
        this.scanObsidian = this.sgObsidian.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("nether-obsidian")).description("Detects unnatural obsidian clusters in the Nether only. Ignores ruined portals automatically.")).defaultValue(true)).build());
        this.obsidianColor = this.sgObsidian.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("obsidian-color")).defaultValue(new SettingColor(30, 30, 30, 255)).visible(() -> this.scanObsidian.get())).build());
        this.maxObsidianCluster = this.sgObsidian.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("max-cluster-size")).description("Maximum obsidian in a cluster before ignoring it (e.g. nether highways). 15 matches a full portal. 0 to disable.")).defaultValue(15)).min(0).sliderMax(50).visible(() -> this.scanObsidian.get())).build());
        this.scanUtility = this.sgUtility.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("utility-blocks")).description("Detect furnaces, hoppers, dispensers, etc.")).defaultValue(true)).build());
        this.utilityColor = this.sgUtility.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("utility-color")).defaultValue(new SettingColor(150, 150, 150, 255)).visible(() -> this.scanUtility.get())).build());
        this.scanDecorative = this.sgDecorative.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("decorative-blocks")).description("Detect brewing stands, crafters, pots, etc.")).defaultValue(true)).build());
        this.decorativeColor = this.sgDecorative.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("decorative-color")).defaultValue(new SettingColor(180, 100, 220, 255)).visible(() -> this.scanDecorative.get())).build());
        this.scanItemFramesSetting = this.sgDecorative.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("item-frames")).description("Detect item frames holding shulker boxes or custom items.")).defaultValue(true)).build());
        this.itemFrameColor = this.sgDecorative.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("item-frame-color")).defaultValue(new SettingColor(255, 100, 255, 200)).visible(() -> this.scanItemFramesSetting.get())).build());
        this.scanBeds = this.sgDecorative.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("beds")).description("Highlight all coloured beds in the surrounding area using their matching dye colour.")).defaultValue(false)).build());
        this.bedFillAlpha = this.sgDecorative.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("bed-fill-alpha")).description("Fill transparency for bed highlights (0 = outline only).")).defaultValue(50)).min(0).max(200).sliderMax(150).visible(() -> this.scanBeds.get())).build());
        this.shapeMode = this.sgRender.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("shape-mode")).defaultValue(ShapeMode.Both)).build());
        this.highlightStyle = this.sgRender.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("highlight-style")).defaultValue(HighlightStyle.GLOW)).build());
        this.glowLayers = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("glow-layers")).defaultValue(4)).min(1).sliderMax(8).visible(() -> this.highlightStyle.get() == HighlightStyle.GLOW || this.highlightStyle.get() == HighlightStyle.PULSE)).build());
        this.glowSpread = this.sgRender.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("glow-spread")).defaultValue(0.05).min(0.01).sliderMax(0.2).visible(() -> this.highlightStyle.get() == HighlightStyle.GLOW || this.highlightStyle.get() == HighlightStyle.PULSE)).build());
        this.glowBaseAlpha = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("glow-base-alpha")).defaultValue(50)).min(4).sliderMax(150).visible(() -> this.highlightStyle.get() == HighlightStyle.GLOW)).build());
        this.spectralLineAlpha = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("line-alpha")).defaultValue(255)).visible(() -> this.highlightStyle.get() == HighlightStyle.SPECTRAL)).build());
        this.spectralFillAlpha = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("fill-alpha")).defaultValue(15)).visible(() -> this.highlightStyle.get() == HighlightStyle.SPECTRAL)).build());
        this.spectralExpand = this.sgRender.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("expand")).defaultValue(0.05).visible(() -> this.highlightStyle.get() == HighlightStyle.SPECTRAL)).build());
        this.pulseSpeed = this.sgRender.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("pulse-speed")).defaultValue(1.0).min(0.1).max(5.0).sliderMax(3.0).visible(() -> this.highlightStyle.get() == HighlightStyle.PULSE)).build());
        this.pulseMinAlpha = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("pulse-min-alpha")).defaultValue(15)).min(0).max(255).sliderMax(100).visible(() -> this.highlightStyle.get() == HighlightStyle.PULSE)).build());
        this.pulseMaxAlpha = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("pulse-max-alpha")).defaultValue(220)).min(0).max(255).sliderMax(255).visible(() -> this.highlightStyle.get() == HighlightStyle.PULSE)).build());
        this.minChestsForBeam = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-chests-for-beam")).description("Minimum chests in a cluster to trigger a beam.")).defaultValue(4)).min(1).sliderMax(20).build());
        this.minBarrelsForBeam = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-barrels-for-beam")).description("Minimum barrels in a cluster to trigger a beam.")).defaultValue(4)).min(1).sliderMax(20).build());
        this.minShulkersForBeam = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-shulkers-for-beam")).description("Minimum shulkers in a cluster to trigger a beam.")).defaultValue(1)).min(1).sliderMax(20).build());
        this.minEnderChestsForBeam = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-ender-chests-for-beam")).description("Minimum ender chests in a cluster to trigger a beam.")).defaultValue(2)).min(1).sliderMax(20).build());
        this.minObsidianForBeam = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-obsidian-for-beam")).description("Minimum obsidian blocks in a cluster to trigger a beam.")).defaultValue(1)).min(1).sliderMax(20).build());
        this.mergeBeams = this.sgBeam.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("merge-beams")).description("Merge beams for nearby clusters to reduce clutter.")).defaultValue(true)).build());
        this.mergeDistance = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("merge-distance")).description("Distance within which beams are merged.")).defaultValue(3.0).min(0.0).sliderMax(10.0).visible(() -> this.mergeBeams.get())).build());
        this.beamStyle = this.sgBeam.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("beam-style")).defaultValue(BeamStyle.GUARDIAN)).build());
        this.beamWidth = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("beam-width")).defaultValue(15)).min(1).sliderMax(100).visible(() -> this.beamStyle.get() == BeamStyle.BOX)).build());
        this.guardianRadius = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("guardian-radius")).defaultValue(0.08).min(0.01).sliderMax(1.0).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
        this.guardianStrands = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("guardian-strands")).defaultValue(4)).min(2).sliderMax(16).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
        this.guardianSpinSpeed = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("guardian-spin-speed")).defaultValue(1.0).min(0.1).sliderMax(5.0).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
        this.stashes = new ConcurrentHashMap<BlockPos, StashType>();
        this.stashClusterMap = new ConcurrentHashMap<BlockPos, StashCluster>();
        this.scannedChunks = new HashSet<ChunkPos>();
        this.dirtyChunks = new HashSet<ChunkPos>();
        this.knownStackedMinecarts = new HashMap<UUID, StackedState>();
        this.itemFrameEntities = new HashMap<Vec3d, ItemFrameEntity>();
        this.glowItemFrameEntities = new HashMap<Vec3d, GlowItemFrameEntity>();
        this.notifiedItemFrames = new HashSet<Vec3d>();
        this.bedPositions = new HashMap<BlockPos, DyeColor>();
        this.stashesDirty = false;
        this.beamsHidden = false;
        this.cleanupTimer = 0;
    }

    public void onActivate() {
        this.clearAllState();
    }

    public void onDeactivate() {
        this.clearAllState();
    }

    @EventHandler
    private void onGameLeft(GameLeftEvent event) {
        this.clearAllState();
    }

    private void clearAllState() {
        this.stashes.clear();
        this.stashClusterMap.clear();
        this.scannedChunks.clear();
        this.dirtyChunks.clear();
        this.knownStackedMinecarts.clear();
        this.itemFrameEntities.clear();
        this.glowItemFrameEntities.clear();
        this.notifiedItemFrames.clear();
        this.bedPositions.clear();
        this.stashesDirty = false;
        this.beamsHidden = false;
    }

    private void toggleBeams() {
        this.beamsHidden = !this.beamsHidden;
        this.info("Beams " + (this.beamsHidden ? "hidden" : "visible"), new Object[0]);
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        if (!this.dirtyChunks.isEmpty()) {
            this.scannedChunks.removeAll(this.dirtyChunks);
            this.dirtyChunks.clear();
        }
        BlockPos playerPos = this.mc.player.getBlockPos();
        this.scanNewChunks(playerPos.getX() >> 4, playerPos.getZ() >> 4);
        this.scanChestMinecarts();
        this.scanItemFrames();
        if (((Boolean)this.scanBeds.get()).booleanValue()) {
            this.scanDecorativeWorldBlocks();
        }
        if (this.stashesDirty) {
            this.stashesDirty = false;
            this.groupStashes();
        }
        if (++this.cleanupTimer >= 60) {
            this.cleanupTimer = 0;
            this.cleanupDistantStashes();
        }
    }

    private boolean isYAllowed(int y) {
        return switch (((YFilterMode)((Object)this.yFilterMode.get())).ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> true;
            case 1 -> {
                if (y >= (Integer)this.minY.get()) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (y <= (Integer)this.maxY.get()) {
                    yield true;
                }
                yield false;
            }
            case 3 -> y >= (Integer)this.minY.get() && y <= (Integer)this.maxY.get();
        };
    }

    private void scanNewChunks(int centerChunkX, int centerChunkZ) {
        int r = (Integer)this.range.get() >> 4;
        int rSq = r * r;
        int scanned = 0;
        for (int d = 0; d <= r; ++d) {
            for (int x = -d; x <= d; ++x) {
                if (this.tryScanChunk(centerChunkX + x, centerChunkZ - d, rSq, centerChunkX, centerChunkZ) && ++scanned >= 64) {
                    return;
                }
                if (d <= 0 || !this.tryScanChunk(centerChunkX + x, centerChunkZ + d, rSq, centerChunkX, centerChunkZ) || ++scanned < 64) continue;
                return;
            }
            for (int z = -d + 1; z < d; ++z) {
                if (this.tryScanChunk(centerChunkX - d, centerChunkZ + z, rSq, centerChunkX, centerChunkZ) && ++scanned >= 64) {
                    return;
                }
                if (!this.tryScanChunk(centerChunkX + d, centerChunkZ + z, rSq, centerChunkX, centerChunkZ) || ++scanned < 64) continue;
                return;
            }
        }
    }

    private boolean tryScanChunk(int cx, int cz, int rSq, int centerCX, int centerCZ) {
        int dx = cx - centerCX;
        int dz = cz - centerCZ;
        if (dx * dx + dz * dz > rSq) {
            return false;
        }
        ChunkPos cp = new ChunkPos(cx, cz);
        if (this.scannedChunks.contains(cp)) {
            return false;
        }
        WorldChunk chunk = this.mc.world.getChunkManager().getWorldChunk(cx, cz);
        if (chunk != null) {
            this.scanChunk(chunk);
            this.scannedChunks.add(cp);
            return true;
        }
        return false;
    }

    private void scanChunk(WorldChunk chunk) {
        ChunkSection[] sections = chunk.getSectionArray();
        int chunkX = chunk.getPos().x << 4;
        int chunkZ = chunk.getPos().z << 4;
        for (int i = 0; i < sections.length; ++i) {
            ChunkSection section = sections[i];
            if (section == null || section.isEmpty()) continue;
            boolean hasStash = false;
            try {
                hasStash = section.hasAny(state -> this.classifyBlock(state.getBlock()) != null);
            }
            catch (Exception e) {
                hasStash = false;
            }
            if (!hasStash) continue;
            int sectionMinY = (chunk.getBottomSectionCoord() + i) * 16;
            for (int x = 0; x < 16; ++x) {
                for (int y = 0; y < 16; ++y) {
                    int worldY = sectionMinY + y;
                    if (!this.isYAllowed(worldY)) continue;
                    for (int z = 0; z < 16; ++z) {
                        BlockState state2 = section.getBlockState(x, y, z);
                        BlockPos pos = new BlockPos(chunkX + x, worldY, chunkZ + z);
                        StashType type = this.classifyBlock(state2.getBlock());
                        if (type == null) continue;
                        this.stashes.put(pos, type);
                        this.stashesDirty = true;
                    }
                }
            }
        }
    }

    private StashType classifyBlock(Block block) {
        if (((Boolean)this.scanChests.get()).booleanValue() && (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST)) {
            return StashType.CHEST;
        }
        if (((Boolean)this.scanBarrels.get()).booleanValue() && block == Blocks.BARREL) {
            return StashType.BARREL;
        }
        if (((Boolean)this.scanEnderChests.get()).booleanValue() && block == Blocks.ENDER_CHEST) {
            return StashType.ENDER_CHEST;
        }
        if (((Boolean)this.scanShulkers.get()).booleanValue() && block instanceof ShulkerBoxBlock) {
            return StashType.SHULKER;
        }
        if (((Boolean)this.scanUtility.get()).booleanValue() && (block == Blocks.FURNACE || block == Blocks.BLAST_FURNACE || block == Blocks.SMOKER || block == Blocks.HOPPER || block == Blocks.DISPENSER || block == Blocks.DROPPER)) {
            return StashType.UTILITY;
        }
        if (((Boolean)this.scanDecorative.get()).booleanValue() && (block == Blocks.BREWING_STAND || block == Blocks.CRAFTER || block == Blocks.CHISELED_BOOKSHELF || block == Blocks.DECORATED_POT)) {
            return StashType.DECORATIVE;
        }
        if (((Boolean)this.scanObsidian.get()).booleanValue() && block == Blocks.OBSIDIAN && this.mc.world != null && this.mc.world.getRegistryKey().equals(World.NETHER)) {
            return StashType.OBSIDIAN;
        }
        return null;
    }

    private void scanChestMinecarts() {
        if (!((Boolean)this.scanChestMinecarts.get()).booleanValue()) {
            return;
        }
        BlockPos playerPos = this.mc.player.getBlockPos();
        int scanRange = (Integer)this.range.get();
        Box searchBox = new Box((double)(playerPos.getX() - scanRange), (double)(playerPos.getY() - scanRange), (double)(playerPos.getZ() - scanRange), (double)(playerPos.getX() + scanRange), (double)(playerPos.getY() + scanRange), (double)(playerPos.getZ() + scanRange));
        List<ChestMinecartEntity> minecarts = this.mc.world.getEntitiesByClass(ChestMinecartEntity.class, searchBox, e -> true);
        ArrayList<Set<ChestMinecartEntity>> clusters = new ArrayList<Set<ChestMinecartEntity>>();
        HashSet<ChestMinecartEntity> assigned = new HashSet<ChestMinecartEntity>();
        for (ChestMinecartEntity m1 : minecarts) {
            if (assigned.contains(m1)) continue;
            Set<ChestMinecartEntity> cluster = new HashSet<ChestMinecartEntity>();
            cluster.add(m1);
            assigned.add(m1);
            for (ChestMinecartEntity m2 : minecarts) {
                if (assigned.contains(m2) || !(m1.squaredDistanceTo(m2) < 0.5)) continue;
                cluster.add(m2);
                assigned.add(m2);
            }
            clusters.add(cluster);
        }
        HashSet<UUID> seenClusterIds = new HashSet<UUID>();
        for (Set<ChestMinecartEntity> cluster : clusters) {
            if (cluster.isEmpty()) continue;
            int count = cluster.size();
            Vec3d centroid = new Vec3d(0.0, 0.0, 0.0);
            UUID clusterId = null;
            for (ChestMinecartEntity m : cluster) {
                centroid = centroid.add(MinecraftCompat.position(m));
                if (clusterId != null && m.getUuid().compareTo(clusterId) >= 0) continue;
                clusterId = m.getUuid();
            }
            centroid = centroid.multiply(1.0 / (double)count);
            BlockPos bpos = BlockPos.ofFloored((Position)centroid);
            seenClusterIds.add(clusterId);
            this.updateStackedMinecartState(clusterId, bpos, centroid, count);
        }
        Iterator<Map.Entry<UUID, StackedState>> it = this.knownStackedMinecarts.entrySet().iterator();
        int removed = 0;
        while (it.hasNext()) {
            Map.Entry<UUID, StackedState> e2 = it.next();
            UUID id = e2.getKey();
            StackedState s = e2.getValue();
            if (seenClusterIds.contains(id) || ++s.missingTicks < 3) continue;
            boolean wasStacked = s.stacked;
            it.remove();
            if (!wasStacked) continue;
            ++removed;
        }
        if (removed > 0 && ((Boolean)this.notification.get()).booleanValue() && this.mc.player != null) {
            this.info("\u00a77Stacked minecart group(s) cleared.", new Object[0]);
        }
    }

    private void updateStackedMinecartState(UUID id, BlockPos bpos, Vec3d centroid, int count) {
        boolean meetsExit;
        int entryThreshold = (Integer)this.stackedMinecartThreshold.get();
        int exitThreshold = Math.max(1, entryThreshold - 1);
        StackedState s = this.knownStackedMinecarts.get(id);
        if (s == null && count < entryThreshold) {
            return;
        }
        if (s == null) {
            s = new StackedState();
        }
        this.knownStackedMinecarts.put(id, s);
        s.observedCount = count;
        s.lastBlockPos = bpos;
        s.lastCentroid = centroid;
        s.missingTicks = 0;
        boolean meetsEntry = count >= entryThreshold;
        boolean bl = meetsExit = count <= exitThreshold;
        if (!s.stacked) {
            if (meetsEntry) {
                if (++s.entryDebounce >= 3) {
                    s.stacked = true;
                    s.confirmedCount = count;
                    if (((Boolean)this.notification.get()).booleanValue() && this.mc.player != null) {
                        this.info("\u00a7dStacked minecarts detected! \u00a7f%d\u00a7d minecarts at one position.", new Object[]{count});
                        this.mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 0.5f);
                    }
                }
            } else {
                s.entryDebounce = 0;
            }
        } else if (meetsExit) {
            if (++s.exitDebounce >= 3) {
                s.stacked = false;
                this.knownStackedMinecarts.remove(id);
                if (((Boolean)this.notification.get()).booleanValue() && this.mc.player != null) {
                    this.info("\u00a77Stacked minecart group resolved.", new Object[0]);
                }
            }
        } else {
            s.exitDebounce = 0;
        }
    }

    private void scanItemFrames() {
        if (!((Boolean)this.scanItemFramesSetting.get()).booleanValue()) {
            return;
        }
        BlockPos playerPos = this.mc.player.getBlockPos();
        int scanRange = (Integer)this.range.get();
        Box searchBox = new Box((double)(playerPos.getX() - scanRange), (double)(playerPos.getY() - scanRange), (double)(playerPos.getZ() - scanRange), (double)(playerPos.getX() + scanRange), (double)(playerPos.getY() + scanRange), (double)(playerPos.getZ() + scanRange));
        HashSet<Vec3d> currentFramePositions = new HashSet<Vec3d>();
        for (ItemFrameEntity frame : this.mc.world.getEntitiesByClass(ItemFrameEntity.class, searchBox, entity -> true)) {
            BlockItem bi;
            ItemStack heldStack = frame.getHeldItemStack();
            if (heldStack.isEmpty()) continue;
            Item item = heldStack.getItem();
            boolean isShulker = item instanceof BlockItem && (bi = (BlockItem)item).getBlock() instanceof ShulkerBoxBlock;
            boolean isCustom = ((List)this.customItems.get()).contains(heldStack.getItem());
            if (!isShulker && !isCustom) continue;
            Vec3d pos2 = MinecraftCompat.position((Entity)frame);
            currentFramePositions.add(pos2);
            if (frame instanceof GlowItemFrameEntity) {
                GlowItemFrameEntity glow = (GlowItemFrameEntity)frame;
                this.glowItemFrameEntities.put(pos2, glow);
            } else {
                this.itemFrameEntities.put(pos2, frame);
            }
            if (!this.notifiedItemFrames.add(pos2) || !((Boolean)this.notification.get()).booleanValue()) continue;
            if (isShulker) {
                this.info("Shulker found in item frame!", new Object[0]);
            } else {
                this.info("Tracked item found in item frame!", new Object[0]);
            }
            this.mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
        }
        this.itemFrameEntities.entrySet().removeIf(e -> !currentFramePositions.contains(e.getKey()));
        this.glowItemFrameEntities.entrySet().removeIf(e -> !currentFramePositions.contains(e.getKey()));
        this.notifiedItemFrames.removeIf(pos -> !this.itemFrameEntities.containsKey(pos) && !this.glowItemFrameEntities.containsKey(pos));
    }

    private void scanDecorativeWorldBlocks() {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        if (!((Boolean)this.scanBeds.get()).booleanValue()) {
            return;
        }
        BlockPos playerPos = this.mc.player.getBlockPos();
        int rangeBlocks = (Integer)this.range.get();
        int chunkRange = (rangeBlocks >> 4) + 1;
        int centerChunkX = playerPos.getX() >> 4;
        int centerChunkZ = playerPos.getZ() >> 4;
        int chunkRangeSq = chunkRange * chunkRange;
        int maxDistSq = rangeBlocks * rangeBlocks;
        this.bedPositions.clear();
        for (int cx = centerChunkX - chunkRange; cx <= centerChunkX + chunkRange; ++cx) {
            for (int cz = centerChunkZ - chunkRange; cz <= centerChunkZ + chunkRange; ++cz) {
                WorldChunk chunk;
                int dx = cx - centerChunkX;
                int dz = cz - centerChunkZ;
                if (dx * dx + dz * dz > chunkRangeSq || (chunk = this.mc.world.getChunkManager().getChunk(cx, cz, ChunkStatus.FULL, false)) == null) continue;
                ChunkSection[] sections = chunk.getSectionArray();
                for (int sectionIdx = 0; sectionIdx < sections.length; ++sectionIdx) {
                    ChunkSection section = sections[sectionIdx];
                    if (section == null || section.isEmpty() || !section.hasAny(state -> state.getBlock() instanceof BedBlock)) continue;
                    int baseY = chunk.sectionIndexToCoord(sectionIdx) << 4;
                    int baseX = cx << 4;
                    int baseZ = cz << 4;
                    for (int lx = 0; lx < 16; ++lx) {
                        for (int ly = 0; ly < 16; ++ly) {
                            for (int lz = 0; lz < 16; ++lz) {
                                BlockState state2 = section.getBlockState(lx, ly, lz);
                                Block block = state2.getBlock();
                                BlockPos pos = new BlockPos(baseX + lx, baseY + ly, baseZ + lz);
                                if (pos.getSquaredDistance((Vec3i)playerPos) > (double)maxDistSq || !(block instanceof BedBlock)) continue;
                                try {
                                    if (state2.get((Property)BedBlock.PART) != BedPart.HEAD) continue;
                                }
                                catch (Exception ignored) {}
                                DyeColor color = ((BedBlock)block).getColor();
                                this.bedPositions.put(pos.toImmutable(), color);
                            }
                        }
                    }
                }
            }
        }
    }

    private SettingColor dyeToColor(DyeColor dye, int alpha) {
        return switch (dye) {
            default -> throw new MatchException(null, null);
            case DyeColor.WHITE -> new SettingColor(255, 255, 255, alpha);
            case DyeColor.ORANGE -> new SettingColor(255, 140, 0, alpha);
            case DyeColor.MAGENTA -> new SettingColor(255, 0, 255, alpha);
            case DyeColor.LIGHT_BLUE -> new SettingColor(100, 200, 255, alpha);
            case DyeColor.YELLOW -> new SettingColor(255, 240, 0, alpha);
            case DyeColor.LIME -> new SettingColor(100, 230, 50, alpha);
            case DyeColor.PINK -> new SettingColor(255, 150, 180, alpha);
            case DyeColor.GRAY -> new SettingColor(100, 100, 100, alpha);
            case DyeColor.LIGHT_GRAY -> new SettingColor(190, 190, 190, alpha);
            case DyeColor.CYAN -> new SettingColor(0, 200, 200, alpha);
            case DyeColor.PURPLE -> new SettingColor(150, 0, 200, alpha);
            case DyeColor.BLUE -> new SettingColor(30, 80, 200, alpha);
            case DyeColor.BROWN -> new SettingColor(130, 80, 30, alpha);
            case DyeColor.GREEN -> new SettingColor(50, 160, 50, alpha);
            case DyeColor.RED -> new SettingColor(220, 30, 30, alpha);
            case DyeColor.BLACK -> new SettingColor(30, 30, 30, alpha);
        };
    }

    private void groupStashes() {
        HashSet<BlockPos> visited = new HashSet<BlockPos>();
        HashSet<BlockPos> active = new HashSet<BlockPos>();
        List<BlockPos> stashKeys = List.copyOf(this.stashes.keySet());
        for (BlockPos startPos : stashKeys) {
            int maxSz;
            StashType type;
            if (visited.contains(startPos) || (type = this.stashes.get(startPos)) == null) continue;
            HashSet<BlockPos> component = new HashSet<BlockPos>();
            LinkedList<BlockPos> queue = new LinkedList<BlockPos>();
            Box structureBox = new Box(startPos);
            queue.add(startPos);
            visited.add(startPos);
            while (!queue.isEmpty()) {
                BlockPos current = (BlockPos)queue.poll();
                component.add(current);
                for (Direction dir : Direction.values()) {
                    BlockPos neighbor = current.offset(dir);
                    if (this.stashes.get(neighbor) != type || !visited.add(neighbor)) continue;
                    queue.add(neighbor);
                    structureBox = structureBox.union(new Box(neighbor));
                }
            }
            if (type == StashType.OBSIDIAN && ((maxSz = ((Integer)this.maxObsidianCluster.get()).intValue()) > 0 && component.size() > maxSz || this.hasCryingObsidianNearby(structureBox.expand(8.0)))) continue;
            BlockPos anchor = this.componentAnchor(component);
            active.add(anchor);
            StashCluster cluster = new StashCluster(structureBox.expand(0.02), component, type);
            this.stashClusterMap.put(anchor, cluster);
        }
        this.stashClusterMap.keySet().retainAll(active);
    }

    private boolean hasCryingObsidianNearby(Box searchBox) {
        int minX = (int)Math.floor(searchBox.minX);
        int minY = (int)Math.floor(searchBox.minY);
        int minZ = (int)Math.floor(searchBox.minZ);
        int maxX = (int)Math.ceil(searchBox.maxX);
        int maxY = (int)Math.ceil(searchBox.maxY);
        int maxZ = (int)Math.ceil(searchBox.maxZ);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        for (int x = minX; x <= maxX; ++x) {
            for (int y = minY; y <= maxY; ++y) {
                for (int z = minZ; z <= maxZ; ++z) {
                    if (this.mc.world.getBlockState((BlockPos)mutable.set(x, y, z)).getBlock() != Blocks.CRYING_OBSIDIAN) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private BlockPos componentAnchor(Set<BlockPos> comp) {
        BlockPos anchor = null;
        for (BlockPos p : comp) {
            if (anchor != null && p.getY() >= anchor.getY() && (p.getY() != anchor.getY() || p.getX() >= anchor.getX())) continue;
            anchor = p;
        }
        return anchor;
    }

    private void cleanupDistantStashes() {
        if (this.mc.player == null) {
            return;
        }
        double distSq = Math.pow((Integer)this.range.get() + 64, 2.0);
        this.stashes.entrySet().removeIf(e -> ((BlockPos)e.getKey()).getSquaredDistance((Position)MinecraftCompat.position((Entity)this.mc.player)) > distSq);
        this.stashClusterMap.entrySet().removeIf(e -> ((StashCluster)e.getValue()).boundingBox.getCenter().squaredDistanceTo(MinecraftCompat.position((Entity)this.mc.player)) > distSq);
        int px = this.mc.player.getBlockPos().getX() >> 4;
        int pz = this.mc.player.getBlockPos().getZ() >> 4;
        int rSq = ((Integer)this.range.get() >> 4) * ((Integer)this.range.get() >> 4);
        this.scannedChunks.removeIf(cp -> (cp.x - px) * (cp.x - px) + (cp.z - pz) * (cp.z - pz) > rSq);
    }

    @EventHandler
    private void onBlockUpdate(BlockUpdateEvent event) {
        if (this.mc.world == null || this.mc.player == null) {
            return;
        }
        StashType type = this.classifyBlock(event.newState.getBlock());
        if (type != null) {
            if (!this.isYAllowed(event.pos.getY())) {
                return;
            }
            this.stashes.put(event.pos, type);
            this.stashesDirty = true;
        } else if (this.stashes.remove(event.pos) != null) {
            this.stashesDirty = true;
        }
        if (event.newState.getBlock() == Blocks.CRYING_OBSIDIAN || event.oldState.getBlock() == Blocks.CRYING_OBSIDIAN) {
            this.stashesDirty = true;
        }
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        ArrayList<BeamData> beamsToRender = new ArrayList<BeamData>();
        HashSet<BlockPos> renderedDoubleChests = new HashSet<BlockPos>();
        for (StashCluster stashCluster : this.stashClusterMap.values()) {
            SettingColor color = this.getStructureColor(stashCluster.type);
            if (color == null) continue;
            for (BlockPos pos : stashCluster.blocks) {
                Box renderBox;
                block27: {
                    if (renderedDoubleChests.contains(pos)) continue;
                    BlockState state = this.mc.world.getBlockState(pos);
                    if (stashCluster.type == StashType.CHEST && state.getBlock() instanceof ChestBlock) {
                        try {
                            ChestType chestType = (ChestType)state.get((Property)ChestBlock.CHEST_TYPE);
                            if (chestType != ChestType.SINGLE) {
                                Direction facing = (Direction)state.get((Property)ChestBlock.FACING);
                                Direction neighborDir = chestType == ChestType.LEFT ? facing.rotateYClockwise() : facing.rotateYCounterclockwise();
                                BlockPos neighborPos = pos.offset(neighborDir);
                                if (stashCluster.blocks.contains(neighborPos)) {
                                    renderBox = this.createPaddedDoubleChestBox(pos, neighborPos);
                                    renderedDoubleChests.add(neighborPos);
                                } else {
                                    renderBox = new Box(pos).expand(0.02);
                                }
                                break block27;
                            }
                            renderBox = new Box(pos).expand(0.02);
                        }
                        catch (Exception e) {
                            renderBox = new Box(pos).expand(0.02);
                        }
                    } else {
                        renderBox = new Box(pos).expand(0.02);
                    }
                }
                if (this.highlightStyle.get() == HighlightStyle.SPECTRAL) {
                    event.renderer.box(renderBox.expand(((Double)this.spectralExpand.get()).doubleValue()), (Color)this.withAlpha(color, (Integer)this.spectralFillAlpha.get()), (Color)this.withAlpha(color, (Integer)this.spectralLineAlpha.get()), ShapeMode.Both, 0);
                    continue;
                }
                if (this.highlightStyle.get() == HighlightStyle.PULSE) {
                    this.renderPulseBox(event, renderBox, color);
                    continue;
                }
                this.renderGlowLayers(event, renderBox, color);
                event.renderer.box(renderBox, (Color)this.withAlpha(color, 0), (Color)color, (ShapeMode)this.shapeMode.get(), 0);
            }
            if (this.beamsHidden) continue;
            int count = stashCluster.blocks.size();
            boolean shouldBeam = false;
            switch (stashCluster.type.ordinal()) {
                case 0: {
                    shouldBeam = count >= (Integer)this.minChestsForBeam.get();
                    break;
                }
                case 1: {
                    shouldBeam = count >= (Integer)this.minBarrelsForBeam.get();
                    break;
                }
                case 2: {
                    shouldBeam = count >= (Integer)this.minShulkersForBeam.get();
                    break;
                }
                case 3: {
                    shouldBeam = count >= (Integer)this.minEnderChestsForBeam.get();
                    break;
                }
                case 4: {
                    shouldBeam = count >= (Integer)this.minObsidianForBeam.get();
                    break;
                }
                default: {
                    shouldBeam = false;
                }
            }
            if (!shouldBeam) continue;
            SettingColor beamColor = this.highlightStyle.get() == HighlightStyle.PULSE ? this.pulseColor(color) : color;
            beamsToRender.add(new BeamData(stashCluster.boundingBox, beamColor));
        }
        if (((Boolean)this.scanChestMinecarts.get()).booleanValue()) {
            for (Map.Entry entry : this.knownStackedMinecarts.entrySet()) {
                SettingColor color;
                StackedState state = (StackedState)entry.getValue();
                if (state.lastBlockPos == null) continue;
                List minecarts = this.mc.world.getEntitiesByClass(ChestMinecartEntity.class, new Box(state.lastBlockPos), entity -> true);
                Box renderBox = minecarts.isEmpty() ? new Box(state.lastBlockPos).expand(0.0625) : this.getMinecartChestBox((ChestMinecartEntity)minecarts.get(0));
                SettingColor settingColor = color = state.stacked ? (SettingColor)this.stackedMinecartColor.get() : (SettingColor)this.chestMinecartColor.get();
                if (this.highlightStyle.get() == HighlightStyle.SPECTRAL) {
                    event.renderer.box(renderBox, (Color)this.withAlpha(color, (Integer)this.spectralFillAlpha.get()), (Color)this.withAlpha(color, (Integer)this.spectralLineAlpha.get()), ShapeMode.Both, 0);
                } else if (this.highlightStyle.get() == HighlightStyle.PULSE) {
                    this.renderPulseBox(event, renderBox, color);
                } else {
                    this.renderGlowLayers(event, renderBox, color);
                    event.renderer.box(renderBox, (Color)this.withAlpha(color, 0), (Color)color, (ShapeMode)this.shapeMode.get(), 0);
                }
                if (this.beamsHidden || !state.stacked) continue;
                beamsToRender.add(new BeamData(renderBox, color));
            }
        }
        this.renderItemFrames(event, beamsToRender);
        if (((Boolean)this.scanBeds.get()).booleanValue()) {
            this.renderBeds(event);
        }
        if (!beamsToRender.isEmpty()) {
            this.renderBeams(event, beamsToRender);
        }
    }

    private void renderItemFrames(Render3DEvent event, List<BeamData> beams) {
        BlockItem bi;
        Item item;
        ItemStack held;
        if (!((Boolean)this.scanItemFramesSetting.get()).booleanValue()) {
            return;
        }
        SettingColor color = (SettingColor)this.itemFrameColor.get();
        for (ItemFrameEntity itemFrameEntity : this.itemFrameEntities.values()) {
            if (itemFrameEntity == null || itemFrameEntity.isRemoved()) continue;
            this.renderEntityBox(event, itemFrameEntity.getBoundingBox(), color);
            held = itemFrameEntity.getHeldItemStack();
            item = held.getItem();
            if (!(item instanceof BlockItem) || !((bi = (BlockItem)item).getBlock() instanceof ShulkerBoxBlock) || this.beamsHidden) continue;
            beams.add(new BeamData(itemFrameEntity.getBoundingBox(), color));
        }
        for (GlowItemFrameEntity glowItemFrameEntity : this.glowItemFrameEntities.values()) {
            if (glowItemFrameEntity == null || glowItemFrameEntity.isRemoved()) continue;
            this.renderEntityBox(event, glowItemFrameEntity.getBoundingBox(), color);
            held = glowItemFrameEntity.getHeldItemStack();
            item = held.getItem();
            if (!(item instanceof BlockItem) || !((bi = (BlockItem)item).getBlock() instanceof ShulkerBoxBlock) || this.beamsHidden) continue;
            beams.add(new BeamData(glowItemFrameEntity.getBoundingBox(), color));
        }
    }

    private void renderEntityBox(Render3DEvent event, Box box, SettingColor color) {
        if (this.highlightStyle.get() == HighlightStyle.SPECTRAL) {
            event.renderer.box(box, (Color)this.withAlpha(color, (Integer)this.spectralFillAlpha.get()), (Color)this.withAlpha(color, (Integer)this.spectralLineAlpha.get()), ShapeMode.Both, 0);
        } else if (this.highlightStyle.get() == HighlightStyle.PULSE) {
            this.renderPulseBox(event, box, color);
        } else {
            this.renderGlowLayers(event, box, color);
            event.renderer.box(box, (Color)this.withAlpha(color, 0), (Color)color, (ShapeMode)this.shapeMode.get(), 0);
        }
    }

    private void renderBeds(Render3DEvent event) {
        if (this.mc.world == null) {
            return;
        }
        int fill = (Integer)this.bedFillAlpha.get();
        for (Map.Entry<BlockPos, DyeColor> entry : this.bedPositions.entrySet()) {
            Box renderBox;
            BlockPos pos = entry.getKey();
            DyeColor dye = entry.getValue();
            BlockState state = this.mc.world.getBlockState(pos);
            if (!(state.getBlock() instanceof BedBlock)) continue;
            Direction facing = (Direction)state.get((Property)BedBlock.FACING);
            BlockPos footPos = pos.offset(facing.getOpposite());
            BlockState footState = this.mc.world.getBlockState(footPos);
            boolean hasFootBlock = footState.getBlock() instanceof BedBlock;
            if (hasFootBlock) {
                double minX = Math.min(pos.getX(), footPos.getX());
                double minZ = Math.min(pos.getZ(), footPos.getZ());
                double maxX = (double)Math.max(pos.getX(), footPos.getX()) + 1.0;
                double maxZ = (double)Math.max(pos.getZ(), footPos.getZ()) + 1.0;
                renderBox = new Box(minX + 0.0625, (double)pos.getY(), minZ + 0.0625, maxX - 0.0625, (double)pos.getY() + 0.5625, maxZ - 0.0625);
            } else {
                renderBox = new Box((double)pos.getX() + 0.0625, (double)pos.getY(), (double)pos.getZ() + 0.0625, (double)pos.getX() + 0.9375, (double)pos.getY() + 0.5625, (double)pos.getZ() + 0.9375);
            }
            SettingColor color = this.dyeToColor(dye, 200);
            if (this.highlightStyle.get() == HighlightStyle.SPECTRAL) {
                event.renderer.box(renderBox, (Color)this.withAlpha(color, fill), (Color)this.withAlpha(color, (Integer)this.spectralLineAlpha.get()), ShapeMode.Both, 0);
                continue;
            }
            if (this.highlightStyle.get() == HighlightStyle.PULSE) {
                this.renderPulseBox(event, renderBox, color);
                continue;
            }
            this.renderGlowLayers(event, renderBox, color);
            event.renderer.box(renderBox, (Color)this.withAlpha(color, fill), (Color)color, ShapeMode.Both, 0);
        }
    }

    private void renderGlowLayers(Render3DEvent event, Box box, SettingColor color) {
        int layers = (Integer)this.glowLayers.get();
        double spread = (Double)this.glowSpread.get();
        int baseAlpha = (Integer)this.glowBaseAlpha.get();
        for (int i = layers; i >= 1; --i) {
            int layerAlpha = Math.max(4, (int)((double)baseAlpha * (1.0 - (double)(i - 1) / (double)layers)));
            event.renderer.box(box.expand(spread * (double)i), (Color)this.withAlpha(color, layerAlpha), (Color)this.withAlpha(color, 0), ShapeMode.Sides, 0);
        }
    }

    private float getPulseFactor() {
        double speed = (Double)this.pulseSpeed.get();
        double t = (double)System.currentTimeMillis() / 1000.0;
        double phase = t * speed * Math.PI * 2.0;
        return (float)((Math.sin(phase) + 1.0) * 0.5);
    }

    private int applyPulse(int baseAlpha) {
        float f = this.getPulseFactor();
        int min = (Integer)this.pulseMinAlpha.get();
        int max = (Integer)this.pulseMaxAlpha.get();
        return Math.min(255, Math.max(0, (int)((float)min + (float)(max - min) * f)));
    }

    private SettingColor pulseColor(SettingColor base) {
        return this.withAlpha(base, this.applyPulse(base.a));
    }

    private void renderPulseBox(Render3DEvent event, Box box, SettingColor base) {
        int pa = this.applyPulse(base.a);
        SettingColor pColor = this.withAlpha(base, pa);
        int layers = (Integer)this.glowLayers.get();
        double spread = (Double)this.glowSpread.get();
        for (int i = layers; i >= 1; --i) {
            double expansion = spread * (double)i;
            double taper = 1.0 - (double)(i - 1) / (double)layers * 0.6;
            int layerAlpha = Math.max(4, (int)((double)pa * taper));
            event.renderer.box(box.expand(expansion), (Color)this.withAlpha(pColor, layerAlpha), (Color)this.withAlpha(pColor, 0), ShapeMode.Sides, 0);
        }
        event.renderer.box(box, (Color)this.withAlpha(pColor, pa / 3), (Color)pColor, ShapeMode.Both, 0);
    }

    private void renderBeams(Render3DEvent event, List<BeamData> beams) {
        if (beams.isEmpty()) {
            return;
        }
        if (((Boolean)this.mergeBeams.get()).booleanValue()) {
            ArrayList<BeamData> merged = new ArrayList<BeamData>();
            double distSq = Math.pow((Double)this.mergeDistance.get(), 2.0);
            for (BeamData beam : beams) {
                boolean skip = false;
                double bx = (beam.box.minX + beam.box.maxX) / 2.0;
                double bz = (beam.box.minZ + beam.box.maxZ) / 2.0;
                for (BeamData m : merged) {
                    double mx = (m.box.minX + m.box.maxX) / 2.0;
                    double mz = (m.box.minZ + m.box.maxZ) / 2.0;
                    if (!(Math.pow(bx - mx, 2.0) + Math.pow(bz - mz, 2.0) <= distSq)) continue;
                    skip = true;
                    break;
                }
                if (skip) continue;
                merged.add(beam);
            }
            beams = merged;
        }
        for (BeamData beam : beams) {
            if (this.beamStyle.get() == BeamStyle.GUARDIAN) {
                this.renderGuardianBeam(event, beam.box, beam.color);
                continue;
            }
            this.renderBoxBeam(event, beam.box, beam.color);
        }
    }

    private void renderBoxBeam(Render3DEvent event, Box anchorBox, SettingColor color) {
        double beamSize = Math.max(0.01, (double)((Integer)this.beamWidth.get()).intValue() / 100.0);
        double centerX = (anchorBox.minX + anchorBox.maxX) / 2.0;
        double centerZ = (anchorBox.minZ + anchorBox.maxZ) / 2.0;
        int worldBot = this.mc.world.getBottomY();
        int worldTop = worldBot + this.mc.world.getHeight();
        Box beamBox = new Box(centerX - beamSize, (double)worldBot, centerZ - beamSize, centerX + beamSize, (double)worldTop, centerZ + beamSize);
        this.renderGlowLayers(event, beamBox, color);
        event.renderer.box(beamBox, (Color)this.withAlpha(color, 60), (Color)color, ShapeMode.Both, 0);
    }

    private void renderGuardianBeam(Render3DEvent event, Box anchorBox, SettingColor color) {
        if (this.mc.world == null) {
            return;
        }
        double cx = (anchorBox.minX + anchorBox.maxX) / 2.0;
        double cz = (anchorBox.minZ + anchorBox.maxZ) / 2.0;
        int worldBot = this.mc.world.getBottomY();
        int worldTop = worldBot + this.mc.world.getHeight();
        double radius = Math.max(0.01, (Double)this.guardianRadius.get());
        int strands = (Integer)this.guardianStrands.get();
        double speed = (Double)this.guardianSpinSpeed.get();
        double rotationRad = (double)(System.currentTimeMillis() % (long)(6000.0 / speed)) / (6000.0 / speed) * Math.PI * 2.0;
        RenderCompat.renderGuardianBeam(event, cx, cz, worldBot, worldTop, radius, strands, rotationRad, color, 160);
        double coreR = radius * 0.25;
        Box coreBox = new Box(cx - coreR, (double)worldBot, cz - coreR, cx + coreR, (double)worldTop, cz + coreR);
        event.renderer.box(coreBox, (Color)this.withAlpha(color, 90), (Color)this.withAlpha(color, 130), ShapeMode.Both, 0);
    }

    private Box getMinecartChestBox(ChestMinecartEntity minecart) {
        Box entityBox = minecart.getBoundingBox();
        double chestSz = 0.875;
        double xPad = (entityBox.getLengthX() - chestSz) / 2.0;
        double zPad = (entityBox.getLengthZ() - chestSz) / 2.0;
        double minY = entityBox.maxY - 0.625;
        return this.newBox(entityBox.minX + xPad, minY, entityBox.minZ + zPad, entityBox.maxX - xPad, entityBox.maxY, entityBox.maxZ - zPad);
    }

    private Box newBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private Box createPaddedDoubleChestBox(BlockPos pos1, BlockPos pos2) {
        double p = 0.0625;
        double minX = Math.min(pos1.getX(), pos2.getX());
        double minY = Math.min(pos1.getY(), pos2.getY());
        double minZ = Math.min(pos1.getZ(), pos2.getZ());
        double maxX = Math.max(pos1.getX(), pos2.getX()) + 1;
        double maxY = Math.max(pos1.getY(), pos2.getY()) + 1;
        double maxZ = Math.max(pos1.getZ(), pos2.getZ()) + 1;
        return new Box(minX + p, minY + p, minZ + p, maxX - p, maxY - p, maxZ - p);
    }

    private SettingColor getStructureColor(StashType type) {
        return switch (type.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> (SettingColor)this.chestColor.get();
            case 1 -> (SettingColor)this.barrelColor.get();
            case 2 -> (SettingColor)this.shulkerColor.get();
            case 3 -> (SettingColor)this.enderColor.get();
            case 4 -> (SettingColor)this.obsidianColor.get();
            case 5 -> (SettingColor)this.utilityColor.get();
            case 6 -> (SettingColor)this.decorativeColor.get();
        };
    }

    private SettingColor withAlpha(SettingColor color, int alpha) {
        return new SettingColor(color.r, color.g, color.b, Math.min(255, Math.max(0, alpha)));
    }

    public void markChunkDirty(ChunkPos cp) {
        this.scannedChunks.remove(cp);
        this.dirtyChunks.add(cp);
        this.stashesDirty = true;
    }

    public static enum YFilterMode {
        NONE,
        ABOVE_Y,
        BELOW_Y,
        BETWEEN;

    }

    public static enum HighlightStyle {
        GLOW,
        SPECTRAL,
        PULSE;

    }

    public static enum BeamStyle {
        BOX,
        GUARDIAN;

    }

    private static enum StashType {
        CHEST,
        BARREL,
        SHULKER,
        ENDER_CHEST,
        OBSIDIAN,
        UTILITY,
        DECORATIVE;

    }

    private static final class StackedState {
        boolean stacked = false;
        int observedCount = 0;
        int confirmedCount = 0;
        int entryDebounce = 0;
        int exitDebounce = 0;
        int missingTicks = 0;
        BlockPos lastBlockPos = null;
        Vec3d lastCentroid = null;

        private StackedState() {
        }
    }

    private static class StashCluster {
        final Box boundingBox;
        final Set<BlockPos> blocks;
        final StashType type;

        StashCluster(Box bb, Set<BlockPos> pb, StashType t) {
            this.boundingBox = bb;
            this.blocks = pb;
            this.type = t;
        }
    }

    private record BeamData(Box box, SettingColor color) {
    }
}

