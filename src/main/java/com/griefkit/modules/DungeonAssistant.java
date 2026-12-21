/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.game.OpenScreenEvent
 *  meteordevelopment.meteorclient.events.render.Render3DEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.renderer.ShapeMode
 *  meteordevelopment.meteorclient.settings.BlockListSetting$Builder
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
 *  meteordevelopment.meteorclient.utils.player.Rotations
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.block.AbstractRailBlock
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockState
 *  net.minecraft.block.Blocks
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.entity.MobSpawnerBlockEntity
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  net.minecraft.client.gui.screen.ingame.InventoryScreen
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.ExperienceOrbEntity
 *  net.minecraft.entity.mob.EndermiteEntity
 *  net.minecraft.entity.mob.HostileEntity
 *  net.minecraft.entity.mob.MobEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.entity.vehicle.ChestMinecartEntity
 *  net.minecraft.fluid.Fluid
 *  net.minecraft.fluid.FluidState
 *  net.minecraft.fluid.Fluids
 *  net.minecraft.item.Item
 *  net.minecraft.item.Items
 *  net.minecraft.registry.Registries
 *  net.minecraft.registry.tag.ItemTags
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.sound.SoundEvent
 *  net.minecraft.sound.SoundEvents
 *  net.minecraft.state.property.Properties
 *  net.minecraft.state.property.Property
 *  net.minecraft.text.MutableText
 *  net.minecraft.text.Text
 *  net.minecraft.util.Formatting
 *  net.minecraft.util.Hand
 *  net.minecraft.util.Identifier
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.ChunkPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Direction$Axis
 *  net.minecraft.util.math.Position
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.world.BlockView
 *  net.minecraft.world.chunk.ChunkSection
 *  net.minecraft.world.chunk.WorldChunk
 */
package com.griefkit.modules;

import com.griefkit.GriefKit;
import com.griefkit.render.RenderCompat;
import com.griefkit.utils.GlowingRegistry;
import com.griefkit.utils.MinecraftCompat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BlockListSetting;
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
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class DungeonAssistant
extends Module {
    private static final int DIMENSION_CHANGE_COOLDOWN_TICKS = 40;
    private static final int INTERACT_TIMEOUT_TICKS = 20;
    private static final int SILENT_SLOT_READ_MAX_RETRIES = 5;
    private final Map<BlockPos, TargetType> targets = new ConcurrentHashMap<BlockPos, TargetType>();
    private final Set<ChunkPos> scannedChunks = new HashSet<ChunkPos>();
    private final Set<BlockPos> checkedContainers = new HashSet<BlockPos>();
    private final List<EndermiteEntity> endermiteTargets = new ArrayList<EndermiteEntity>();
    private final List<ExperienceOrbEntity> xpOrbTargets = new ArrayList<ExperienceOrbEntity>();
    private final List<MobEntity> spawnerMobTargets = new ArrayList<MobEntity>();
    private final Set<Integer> notifiedEndermites = new HashSet<Integer>();
    private final Set<Integer> notifiedSpawnerMobs = new HashSet<Integer>();
    private final Set<Integer> spawnerMobGlowingIds = new HashSet<Integer>();
    private final Set<Integer> checkedEntityIds = new HashSet<Integer>();
    private final Set<Integer> notifiedAnomalousMinecarts = new HashSet<Integer>();
    private final Set<BlockPos> spawnerTorches = new HashSet<BlockPos>();
    private final Set<BlockPos> activeSpawners = new HashSet<BlockPos>();
    private int spawnerActionBarCooldown = 0;
    private boolean isBreaking = false;
    private boolean isBreakingEntity = false;
    private boolean isBreakingChest = false;
    private BlockPos blockToBreak = null;
    private Entity entityToBreak = null;
    private int breakDelayTimer = 0;
    private int previousSlot = -1;
    private int brokenChestsCount = 0;
    private int lootFoundCount = 0;
    private boolean wasAutoOpened = false;
    private boolean hasPlayedSoundForCurrentScreen = false;
    private BlockPos lastOpenedContainer = null;
    private Entity lastOpenedEntity = null;
    private int interactTimeoutTimer = 0;
    private boolean silentOpenPending = false;
    private boolean silentFoundWhitelisted = false;
    private boolean pendingBreakCheck = false;
    private int silentSlotReadRetryTimer = 0;
    private String lastDimension = "";
    private int dimensionChangeCooldown = 0;
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgBlocks = this.settings.createGroup("Targets - Blocks");
    private final SettingGroup sgAnomalies = this.settings.createGroup("Targets - Anomalies");
    private final SettingGroup sgEntities = this.settings.createGroup("Targets - Entities");
    private final SettingGroup sgAutomation = this.settings.createGroup("Automation");
    private final SettingGroup sgSafety = this.settings.createGroup("Safety");
    private final SettingGroup sgBeam = this.settings.createGroup("Beams");
    private final Setting<Integer> range = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("range")).description("Detection range in chunks (1 chunk = 16 blocks). High values impact performance.")).defaultValue(16)).min(1).max(128).sliderMin(1).sliderMax(64).build());
    private final Setting<Integer> dungeonYLevel = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("dungeon-y-level")).description("Maximum Y level to scan. Anything above this is ignored.")).defaultValue(100)).min(-64).max(320).sliderMin(-64).sliderMax(320).onChanged(v -> {
        this.scannedChunks.clear();
        int maxY = v;
        this.targets.entrySet().removeIf(entry -> {
            TargetType type = (TargetType)((Object)((Object)((Object)entry.getValue())));
            if (type == TargetType.CHEST_MINECART || type == TargetType.MISROTATED_CHEST_MINECART || type == TargetType.DISPLACED_CHEST_MINECART) {
                return false;
            }
            return ((BlockPos)entry.getKey()).getY() > maxY;
        });
    })).build());
    private final Setting<RenderMode> renderMode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("render-mode")).description("GLOW = layered bloom boxes. SPECTRAL = outline shader for entities, subtle fill for blocks. PULSE = fading in/out highlight.")).defaultValue(RenderMode.GLOW)).onChanged(v -> this.rebuildSpectralRegistry())).build());
    private final Setting<Integer> glowLayers = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("glow-layers")).description("Number of bloom layers rendered around each target.")).defaultValue(4)).min(1).sliderMax(8).visible(() -> this.renderMode.get() == RenderMode.GLOW || this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<Double> glowSpread = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("glow-spread")).description("How far each bloom layer expands outward (in blocks).")).defaultValue(0.04).min(0.01).sliderMax(0.15).visible(() -> this.renderMode.get() == RenderMode.GLOW || this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<Integer> glowBaseAlpha = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("glow-base-alpha")).description("Alpha of the innermost glow layer (0-255).")).defaultValue(60)).min(10).sliderMax(150).visible(() -> this.renderMode.get() == RenderMode.GLOW)).build());
    private final Setting<Integer> spectralBlockFillAlpha = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("spectral-block-fill-alpha")).description("Fill alpha for block targets in SPECTRAL mode (0 = invisible, 30 = subtle).")).defaultValue(30)).min(0).max(120).sliderMax(80).visible(() -> this.renderMode.get() == RenderMode.SPECTRAL)).build());
    private final Setting<Double> pulseSpeed = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("pulse-speed")).description("Pulse cycle speed. 1.0 = one full fade in/out per second.")).defaultValue(1.0).min(0.1).max(5.0).sliderMax(3.0).visible(() -> this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<Integer> pulseMinAlpha = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("pulse-min-alpha")).description("Lowest alpha reached during the pulse (0 = invisible).")).defaultValue(15)).min(0).max(255).sliderMax(100).visible(() -> this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<Integer> pulseMaxAlpha = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("pulse-max-alpha")).description("Peak alpha reached during the pulse.")).defaultValue(220)).min(15).max(255).sliderMax(255).visible(() -> this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<BeamStyle> beamStyle = this.sgBeam.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("beam-style")).description("BOX = simple axis-aligned box beam. GUARDIAN = spinning guardian-style beam.")).defaultValue(BeamStyle.GUARDIAN)).build());
    private final Setting<Integer> beamWidth = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("beam-width")).description("Box beam width (in hundredths of a block).")).defaultValue(15)).min(5).max(50).sliderMin(5).sliderMax(50).visible(() -> this.beamStyle.get() == BeamStyle.BOX)).build());
    private final Setting<Boolean> mergeBeams = this.sgBeam.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("merge-beams")).description("Merge beams for nearby targets to reduce clutter.")).defaultValue(true)).build());
    private final Setting<Double> mergeDistance = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("merge-distance")).description("Distance within which beams are merged.")).defaultValue(2.0).min(0.0).sliderMax(10.0).visible(() -> this.mergeBeams.get())).build());
    private final Setting<Double> guardianBeamRadius = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("guardian-radius")).description("Radius of the guardian beam strands from centre (blocks).")).defaultValue(0.08).min(0.01).max(0.6).sliderMax(0.3).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Integer> guardianStrands = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("guardian-strands")).description("Number of spinning flat quads that make up the beam (2-8).")).defaultValue(4)).min(2).max(8).sliderMax(8).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Double> guardianSpinSpeed = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("guardian-spin-speed")).description("How fast the beam rotates. 1.0 = one full revolution every ~6 seconds.")).defaultValue(1.0).min(0.1).max(5.0).sliderMax(3.0).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Integer> guardianCoreAlpha = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("guardian-core-alpha")).description("Alpha of the solid centre core of the guardian beam (0 = no core).")).defaultValue(90)).min(0).max(255).sliderMax(200).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Integer> guardianStrandAlpha = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("guardian-strand-alpha")).description("Alpha of the outer spinning strands.")).defaultValue(160)).min(10).max(255).sliderMax(255).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Boolean> guardianGlow = this.sgBeam.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("guardian-glow")).description("Add a soft bloom halo around the guardian beam.")).defaultValue(true)).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Double> guardianGlowRadius = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("guardian-glow-radius")).description("Radius of the bloom halo around the guardian beam.")).defaultValue(0.18).min(0.02).max(1.0).sliderMax(0.5).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN && (Boolean)this.guardianGlow.get() != false)).build());
    private final Setting<ChestBeamMode> chestBeamMode = this.sgBeam.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("chest-beam-mode")).description("Connecting beams from chests to the sky. NONE = disabled. NEAREST = beam on closest chest only. ALL = beams on every chest in range.")).defaultValue(ChestBeamMode.NONE)).build());
    private final Setting<Integer> chestBeamMinY = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("chest-beam-y-level")).description("Only renders beams on chests at or above this Y level.")).defaultValue(-64)).min(-64).max(320).sliderMin(-64).sliderMax(320).visible(() -> this.chestBeamMode.get() != ChestBeamMode.NONE)).build());
    private final Setting<SettingColor> chestBeamColor = this.sgBeam.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("chest-beam-color")).description("Color of the beams drawn on chests.")).defaultValue(new SettingColor(255, 215, 0, 180)).visible(() -> this.chestBeamMode.get() != ChestBeamMode.NONE)).build());
    private final Setting<SpawnerBeamMode> spawnerBeamMode = this.sgBeam.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("spawner-beam-mode")).description("Renders beams to the sky for active spawners to notify where they actually are.")).defaultValue(SpawnerBeamMode.ALL)).build());
    private final Setting<SettingColor> spawnerBeamColor = this.sgBeam.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("spawner-beam-color")).description("Color of the active spawner beams.")).defaultValue(new SettingColor(255, 50, 50, 180)).visible(() -> this.spawnerBeamMode.get() != SpawnerBeamMode.NONE)).build());
    private final Setting<Boolean> trackSpawners = this.sgBlocks.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("track-spawners")).description("Highlight monster spawners.")).defaultValue(true)).build());
    private final Setting<SettingColor> spawnerColor = this.sgBlocks.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("spawner-color")).description("Monster spawner highlight color.")).defaultValue(new SettingColor(255, 0, 0, 255)).visible(() -> this.trackSpawners.get())).build());
    private final Setting<Boolean> highlightSpawnerTorches = this.sgBlocks.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("highlight-spawner-torches")).description("Highlights torches within 5 blocks of a spawner.")).defaultValue(true)).visible(() -> this.trackSpawners.get())).build());
    private final Setting<SettingColor> spawnerTorchColor = this.sgBlocks.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("spawner-torch-color")).description("Color for torches near spawners.")).defaultValue(new SettingColor(255, 255, 0, 255)).visible(() -> (Boolean)this.trackSpawners.get() != false && (Boolean)this.highlightSpawnerTorches.get() != false)).build());
    private final Setting<Boolean> trackChests = this.sgBlocks.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("track-chests")).description("Highlight chests and count broken ones.")).defaultValue(true)).build());
    private final Setting<SettingColor> chestColor = this.sgBlocks.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("chest-color")).description("Chest highlight color.")).defaultValue(new SettingColor(255, 215, 0, 255)).visible(() -> this.trackChests.get())).build());
    private final Setting<Boolean> scanCustomBlocks = this.sgBlocks.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("scan-blocks")).description("Highlight selected blocks in the surrounding area.")).defaultValue(true)).onChanged(v -> {
        this.targets.entrySet().removeIf(e -> e.getValue() == TargetType.CUSTOM_BLOCK);
        this.scannedChunks.clear();
    })).build());
    private final Setting<List<Block>> filterBlocks = this.sgBlocks.add((Setting)((BlockListSetting.Builder)((BlockListSetting.Builder)((BlockListSetting.Builder)((BlockListSetting.Builder)((BlockListSetting.Builder)new BlockListSetting.Builder().name("blocks")).description("Blocks to search for and highlight in the world.")).defaultValue(List.of(Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.COBBLED_DEEPSLATE, Blocks.NETHERRACK))).onChanged(v -> {
        this.targets.entrySet().removeIf(e -> e.getValue() == TargetType.CUSTOM_BLOCK);
        this.scannedChunks.clear();
    })).visible(() -> this.scanCustomBlocks.get())).build());
    private final Setting<SettingColor> customBlockColor = this.sgBlocks.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("block-color")).description("Highlight color for the selected blocks.")).defaultValue(new SettingColor(128, 200, 128, 255)).visible(() -> this.scanCustomBlocks.get())).build());
    private final Setting<Keybind> toggleBlocksKey = this.sgBlocks.add((Setting)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)new KeybindSetting.Builder().name("toggle-key")).description("Key to toggle custom block scanning on/off.")).defaultValue(Keybind.none())).action(() -> {
        if (this.mc.currentScreen != null) {
            return;
        }
        boolean newValue = (Boolean)this.scanCustomBlocks.get() == false;
        this.scanCustomBlocks.set(newValue);
        if (this.mc.player != null) {
            this.info("Custom Blocks Highlight toggled %s.", new Object[]{newValue ? "\u00a7aON" : "\u00a7cOFF"});
        }
    }).build());
    private final Setting<Boolean> trackMisrotatedDeepslate = this.sgAnomalies.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("misrotated-deepslate")).description("Highlights Deepslate blocks facing the wrong direction (axis \u2260 Y).")).defaultValue(false)).onChanged(v -> {
        this.targets.entrySet().removeIf(e -> e.getValue() == TargetType.MISROTATED_DEEPSLATE);
        this.scannedChunks.clear();
    })).build());
    private final Setting<SettingColor> misrotatedDeepslateColor = this.sgAnomalies.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("misrotated-deepslate-color")).description("Highlight color for misrotated Deepslate blocks.")).defaultValue(new SettingColor(0, 180, 255, 255)).visible(() -> this.trackMisrotatedDeepslate.get())).build());
    private final Setting<Boolean> trackLowYStoneDirt = this.sgAnomalies.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("low-y-stone-dirt")).description("Highlights Stone and Dirt below a specified Y level.")).defaultValue(false)).onChanged(v -> {
        this.targets.entrySet().removeIf(e -> e.getValue() == TargetType.LOW_Y_STONE_DIRT);
        this.scannedChunks.clear();
    })).build());
    private final Setting<Integer> lowYLevel = this.sgAnomalies.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("low-y-level")).description("The Y level below which Stone and Dirt will be highlighted.")).defaultValue(-5)).min(-64).max(320).visible(() -> this.trackLowYStoneDirt.get())).onChanged(v -> {
        this.targets.entrySet().removeIf(e -> e.getValue() == TargetType.LOW_Y_STONE_DIRT);
        this.scannedChunks.clear();
    })).build());
    private final Setting<SettingColor> lowYStoneDirtColor = this.sgAnomalies.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("low-y-color")).description("Highlight color for Stone and Dirt below the Y level.")).defaultValue(new SettingColor(128, 128, 128, 255)).visible(() -> this.trackLowYStoneDirt.get())).build());
    private final Setting<Boolean> trackChestMinecarts = this.sgEntities.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("track-chest-minecarts")).description("Highlight chest minecarts.")).defaultValue(true)).build());
    private final Setting<SettingColor> chestMinecartColor = this.sgEntities.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("chest-minecart-color")).description("Chest minecart highlight color.")).defaultValue(new SettingColor(255, 180, 0, 255)).visible(() -> this.trackChestMinecarts.get())).build());
    private final Setting<Boolean> trackAnomalousMinecarts = this.sgEntities.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("minecart-anomalies")).description("Highlights chest minecarts that are physically displaced or facing wrong angles.")).defaultValue(true)).visible(() -> this.trackChestMinecarts.get())).build());
    private final Setting<SettingColor> misrotatedMinecartColor = this.sgEntities.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("misrotated-minecart-color")).description("Color for misrotated chest minecarts.")).defaultValue(new SettingColor(180, 0, 255, 255)).visible(() -> (Boolean)this.trackChestMinecarts.get() != false && (Boolean)this.trackAnomalousMinecarts.get() != false)).build());
    private final Setting<SettingColor> displacedMinecartColor = this.sgEntities.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("displaced-minecart-color")).description("Color for physically displaced chest minecarts.")).defaultValue(new SettingColor(0, 255, 255, 255)).visible(() -> (Boolean)this.trackChestMinecarts.get() != false && (Boolean)this.trackAnomalousMinecarts.get() != false)).build());
    private final Setting<Boolean> trackEndermites = this.sgEntities.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("track-endermites")).description("Highlights Endermites in the Overworld.")).defaultValue(false)).build());
    private final Setting<SettingColor> endermiteColor = this.sgEntities.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("endermite-color")).description("The highlight color for Endermites.")).defaultValue(new SettingColor(138, 43, 226, 255)).visible(() -> this.trackEndermites.get())).build());
    private final Setting<Boolean> trackXpOrbs = this.sgEntities.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("track-xp-orbs")).description("Highlights Experience Orbs in the world.")).defaultValue(true)).build());
    private final Setting<SettingColor> xpOrbColor = this.sgEntities.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("xp-orb-color")).description("The highlight color for Experience Orbs.")).defaultValue(new SettingColor(255, 255, 0, 255)).visible(() -> this.trackXpOrbs.get())).build());
    private final Setting<Boolean> trackSpawnerMobs = this.sgEntities.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("track-spawner-mobs")).description("Highlights mobs within 5 blocks of a spawner, indicating activity without leaking coords.")).defaultValue(true)).build());
    private final Setting<Double> spawnerChestRadius = this.sgEntities.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("spawner-chest-radius")).description("Only treats a spawner as active if a chest is found within this radius (to prevent false flags).")).defaultValue(6.0).min(1.0).sliderMax(15.0).visible(() -> this.trackSpawnerMobs.get())).build());
    private final Setting<SettingColor> spawnerMobColor = this.sgEntities.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("spawner-mob-color")).description("The highlight color for mobs near a spawner.")).defaultValue(new SettingColor(255, 100, 0, 255)).visible(() -> this.trackSpawnerMobs.get())).build());
    private final Setting<SettingColor> activeSpawnerColor = this.sgEntities.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("active-spawner-color")).description("Highlight color for spawners that currently have mobs near them.")).defaultValue(new SettingColor(255, 50, 50, 255)).visible(() -> this.trackSpawnerMobs.get())).build());
    private final Setting<Double> spawnerAlertVolume = this.sgEntities.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("alert-volume")).description("Volume of the spawner activation alert sound.")).defaultValue(1.0).min(0.0).sliderMax(1.0).visible(() -> this.trackSpawnerMobs.get())).build());
    private final Setting<Boolean> autoOpen = this.sgAutomation.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-open")).description("Automatically opens and checks nearby containers.")).defaultValue(true)).build());
    private final Setting<Boolean> silentMode = this.sgAutomation.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("silent-mode")).description("Open containers invisibly and switch tools silently.")).defaultValue(true)).visible(() -> this.autoOpen.get())).build());
    private final Setting<Boolean> autoBreak = this.sgAutomation.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-break")).description("Automatically break empty containers after opening them.")).defaultValue(true)).build());
    private final Setting<Integer> breakDelay = this.sgAutomation.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("break-delay")).description("Ticks to wait before breaking an empty container.")).defaultValue(5)).min(0).max(40).sliderMin(0).sliderMax(20).visible(() -> this.autoBreak.get())).build());
    private final Setting<List<Item>> whitelistedItems = this.sgAutomation.add((Setting)((ItemListSetting.Builder)((ItemListSetting.Builder)((ItemListSetting.Builder)((ItemListSetting.Builder)new ItemListSetting.Builder().name("whitelisted-items")).description("Items to look for \u2014 if found the container is left open and a sound plays.")).defaultValue(List.of(Items.ENCHANTED_GOLDEN_APPLE, Items.ENDER_CHEST, Items.SHULKER_BOX, Items.WHITE_SHULKER_BOX, Items.ORANGE_SHULKER_BOX, Items.MAGENTA_SHULKER_BOX, Items.LIGHT_BLUE_SHULKER_BOX, Items.YELLOW_SHULKER_BOX, Items.LIME_SHULKER_BOX, Items.PINK_SHULKER_BOX, Items.GRAY_SHULKER_BOX, Items.LIGHT_GRAY_SHULKER_BOX, Items.CYAN_SHULKER_BOX, Items.PURPLE_SHULKER_BOX, Items.BLUE_SHULKER_BOX, Items.BROWN_SHULKER_BOX, Items.GREEN_SHULKER_BOX, Items.RED_SHULKER_BOX, Items.BLACK_SHULKER_BOX))).visible(() -> this.autoOpen.get())).build());
    private final Setting<Boolean> autoBreakSpawners = this.sgAutomation.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-break-spawners")).description("Automatically break spawners in range.")).defaultValue(false)).build());
    private final Setting<Integer> spawnerBreakRange = this.sgAutomation.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("spawner-break-range")).description("Range in blocks to break spawners.")).defaultValue(5)).min(1).max(10).sliderRange(1, 10).visible(() -> this.autoBreakSpawners.get())).build());
    private final Setting<Integer> spawnerBreakDelay = this.sgAutomation.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("spawner-break-delay")).description("Ticks to wait before breaking a spawner.")).defaultValue(5)).min(0).max(20).visible(() -> this.autoBreakSpawners.get())).build());
    private final Setting<Boolean> prioritizeSpawners = this.sgAutomation.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("prioritize-spawners")).description("Break spawners before opening chests when both auto-break and auto-open are active.")).defaultValue(true)).visible(() -> (Boolean)this.autoOpen.get() != false && (Boolean)this.autoBreakSpawners.get() != false)).build());
    private final Setting<Boolean> autoDisableOnLowHealth = this.sgSafety.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("auto-disable-on-low-health")).description("Automatically disables the module if health is critically low with a totem equipped.")).defaultValue(true)).build());
    private final Setting<Integer> lowHealthThreshold = this.sgSafety.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("low-health-threshold")).description("Health level (in hearts) to trigger auto-disable.")).defaultValue(3)).min(1).max(10).sliderRange(1, 5).visible(() -> this.autoDisableOnLowHealth.get())).build());

    private static Item optItem(String path) {
        Identifier id = Identifier.ofVanilla((String)path);
        return Registries.ITEM.containsId(id) ? (Item)Registries.ITEM.get(id) : null;
    }

    private static Block optBlock(String path) {
        Identifier id = Identifier.ofVanilla((String)path);
        return Registries.BLOCK.containsId(id) ? (Block)Registries.BLOCK.get(id) : null;
    }

    public DungeonAssistant() {
        super(Categories.Render, "dungeon-assistant", "Highlights dungeon elements: spawners, chests, and dungeon blocks.");
    }

    public void onActivate() {
        this.targets.clear();
        this.scannedChunks.clear();
        this.checkedContainers.clear();
        this.endermiteTargets.clear();
        this.xpOrbTargets.clear();
        this.spawnerMobTargets.clear();
        this.notifiedEndermites.clear();
        this.notifiedSpawnerMobs.clear();
        this.spawnerMobGlowingIds.clear();
        this.checkedEntityIds.clear();
        this.notifiedAnomalousMinecarts.clear();
        this.spawnerTorches.clear();
        this.activeSpawners.clear();
        this.spawnerActionBarCooldown = 0;
        this.brokenChestsCount = 0;
        this.lootFoundCount = 0;
        this.isBreakingChest = false;
        this.hasPlayedSoundForCurrentScreen = false;
        GlowingRegistry.clear();
        if (this.mc.player != null && this.mc.world != null) {
            this.info("\u00a76Dungeon Assistant activated", new Object[0]);
            if (this.mc.world.getRegistryKey() != null) {
                this.lastDimension = this.mc.world.getRegistryKey().getValue().toString();
            }
        }
        this.rebuildSpectralRegistry();
    }

    public void onDeactivate() {
        if (this.isBreaking && this.mc.interactionManager != null) {
            this.mc.interactionManager.cancelBlockBreaking();
        }
        this.restoreSlot();
        GlowingRegistry.clear();
        this.targets.clear();
        this.scannedChunks.clear();
        this.checkedContainers.clear();
        this.endermiteTargets.clear();
        this.xpOrbTargets.clear();
        this.spawnerMobTargets.clear();
        this.notifiedEndermites.clear();
        this.notifiedSpawnerMobs.clear();
        this.spawnerMobGlowingIds.clear();
        this.checkedEntityIds.clear();
        this.notifiedAnomalousMinecarts.clear();
        this.spawnerTorches.clear();
        this.activeSpawners.clear();
        this.spawnerActionBarCooldown = 0;
        this.resetSoftState();
    }

    @EventHandler
    private void onOpenScreen(OpenScreenEvent event) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        if (this.wasAutoOpened) {
            this.interactTimeoutTimer = 0;
            if (((Boolean)this.autoOpen.get()).booleanValue() && ((Boolean)this.silentMode.get()).booleanValue() && event.screen instanceof HandledScreen && !(event.screen instanceof InventoryScreen)) {
                this.silentOpenPending = true;
                this.silentSlotReadRetryTimer = 0;
            }
            return;
        }
        HitResult hit = this.mc.crosshairTarget;
        if (hit != null) {
            EntityHitResult entityHit;
            if (hit.getType() == HitResult.Type.BLOCK) {
                this.lastOpenedContainer = ((BlockHitResult)hit).getBlockPos();
                this.lastOpenedEntity = null;
            } else if (hit.getType() == HitResult.Type.ENTITY && (entityHit = (EntityHitResult)hit).getEntity() instanceof ChestMinecartEntity) {
                this.lastOpenedEntity = entityHit.getEntity();
                this.lastOpenedContainer = null;
            }
        }
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        if (this.performSafetyChecks()) {
            return;
        }
        this.updateBreakingLogic();
        this.updateContainerLogic();
        this.updateScanningLogic();
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        Box entityBox;
        SettingColor color;
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        boolean isSpectral = this.renderMode.get() == RenderMode.SPECTRAL;
        boolean isPulse = this.renderMode.get() == RenderMode.PULSE;
        HashSet<BlockPos> toRemove = new HashSet<BlockPos>();
        ArrayList<BeamData> beamsToRender = new ArrayList<BeamData>();
        for (Map.Entry<BlockPos, TargetType> entry : this.targets.entrySet()) {
            SettingColor color2;
            Box renderBox;
            BlockPos pos2 = entry.getKey();
            TargetType type = entry.getValue();
            if (type == TargetType.CHEST_MINECART || type == TargetType.MISROTATED_CHEST_MINECART || type == TargetType.DISPLACED_CHEST_MINECART) {
                Box queryBox = new Box(pos2).expand(0.5);
                List minecarts = this.mc.world.getEntitiesByClass(ChestMinecartEntity.class, queryBox, entity -> true);
                if (minecarts.isEmpty()) {
                    toRemove.add(pos2);
                    continue;
                }
                ChestMinecartEntity cart = (ChestMinecartEntity)minecarts.get(0);
                renderBox = this.getMinecartChestBox(cart);
                color2 = this.getColor(type);
                if (type == TargetType.MISROTATED_CHEST_MINECART || type == TargetType.DISPLACED_CHEST_MINECART) {
                    beamsToRender.add(new BeamData(renderBox, color2));
                }
            } else {
                if (!this.mc.world.getChunkManager().isChunkLoaded(pos2.getX() >> 4, pos2.getZ() >> 4)) continue;
                if (this.mc.world.getBlockState(pos2).isAir()) {
                    toRemove.add(pos2);
                    continue;
                }
                Block currentBlock = this.mc.world.getBlockState(pos2).getBlock();
                if (!(type != TargetType.SPAWNER && type != TargetType.CHEST && type != TargetType.MISROTATED_DEEPSLATE && type != TargetType.LOW_Y_STONE_DIRT || this.validateBlockType(currentBlock, type))) {
                    toRemove.add(pos2);
                    continue;
                }
                renderBox = this.createPaddedBox(pos2);
                color2 = this.getColor(type);
                if (type == TargetType.SPAWNER && this.activeSpawners.contains(pos2)) {
                    color2 = (SettingColor)this.activeSpawnerColor.get();
                }
            }
            if (color2 == null) continue;
            if (isSpectral) {
                int fillAlpha = type == TargetType.CHEST_MINECART || type == TargetType.MISROTATED_CHEST_MINECART || type == TargetType.DISPLACED_CHEST_MINECART ? 0 : (Integer)this.spectralBlockFillAlpha.get();
                int outlineAlpha = type == TargetType.CHEST_MINECART || type == TargetType.MISROTATED_CHEST_MINECART || type == TargetType.DISPLACED_CHEST_MINECART ? 200 : 0;
                event.renderer.box(renderBox, (Color)this.withAlpha(color2, fillAlpha), (Color)this.withAlpha(color2, outlineAlpha), ShapeMode.Sides, 0);
                continue;
            }
            if (isPulse) {
                this.renderPulseBox(event, renderBox, color2);
                continue;
            }
            this.renderGlowLayers(event, renderBox, color2);
            event.renderer.box(renderBox, (Color)this.withAlpha(color2, 0), (Color)color2, ShapeMode.Lines, 0);
        }
        for (BlockPos blockPos : toRemove) {
            this.targets.remove(blockPos);
        }
        if (!this.spawnerTorches.isEmpty() && ((Boolean)this.trackSpawners.get()).booleanValue() && ((Boolean)this.highlightSpawnerTorches.get()).booleanValue()) {
            SettingColor torchColor = (SettingColor)this.spawnerTorchColor.get();
            for (BlockPos pos2 : this.spawnerTorches) {
                if (!this.mc.world.getChunkManager().isChunkLoaded(pos2.getX() >> 4, pos2.getZ() >> 4)) continue;
                Box torchBox = this.createPaddedBox(pos2);
                if (isSpectral) {
                    event.renderer.box(torchBox, (Color)this.withAlpha(torchColor, (Integer)this.spectralBlockFillAlpha.get()), (Color)this.withAlpha(torchColor, 0), ShapeMode.Sides, 0);
                    continue;
                }
                if (isPulse) {
                    this.renderPulseBox(event, torchBox, torchColor);
                    continue;
                }
                this.renderGlowLayers(event, torchBox, torchColor);
                event.renderer.box(torchBox, (Color)this.withAlpha(torchColor, 0), (Color)torchColor, ShapeMode.Lines, 0);
            }
        }
        if (((Boolean)this.trackEndermites.get()).booleanValue() && !this.endermiteTargets.isEmpty()) {
            color = (SettingColor)this.endermiteColor.get();
            for (EndermiteEntity endermite : this.endermiteTargets) {
                if (!endermite.isAlive()) continue;
                entityBox = endermite.getBoundingBox();
                beamsToRender.add(new BeamData(entityBox, color));
                if (isSpectral) {
                    event.renderer.box(entityBox, (Color)this.withAlpha(color, 0), (Color)this.withAlpha(color, 200), ShapeMode.Lines, 0);
                    continue;
                }
                if (isPulse) {
                    this.renderPulseBox(event, entityBox, color);
                    continue;
                }
                this.renderGlowLayers(event, entityBox, color);
                event.renderer.box(entityBox, (Color)this.withAlpha(color, 0), (Color)color, ShapeMode.Lines, 0);
            }
        }
        if (((Boolean)this.trackXpOrbs.get()).booleanValue() && !this.xpOrbTargets.isEmpty()) {
            color = (SettingColor)this.xpOrbColor.get();
            for (ExperienceOrbEntity orb : this.xpOrbTargets) {
                if (!orb.isAlive()) continue;
                Box orbBox = orb.getBoundingBox();
                if (isSpectral) {
                    event.renderer.box(orbBox, (Color)this.withAlpha(color, 0), (Color)this.withAlpha(color, 200), ShapeMode.Lines, 0);
                    continue;
                }
                if (isPulse) {
                    this.renderPulseBox(event, orbBox, color);
                    continue;
                }
                this.renderGlowLayers(event, orbBox, color);
                event.renderer.box(orbBox, (Color)this.withAlpha(color, 0), (Color)color, ShapeMode.Lines, 0);
            }
        }
        if (((Boolean)this.trackSpawnerMobs.get()).booleanValue() && !this.spawnerMobTargets.isEmpty()) {
            color = (SettingColor)this.spawnerMobColor.get();
            for (MobEntity mob : this.spawnerMobTargets) {
                if (!mob.isAlive()) continue;
                entityBox = mob.getBoundingBox();
                if (isSpectral) {
                    event.renderer.box(entityBox, (Color)this.withAlpha(color, 0), (Color)this.withAlpha(color, 200), ShapeMode.Lines, 0);
                    continue;
                }
                if (isPulse) {
                    this.renderPulseBox(event, entityBox, color);
                    continue;
                }
                this.renderGlowLayers(event, entityBox, color);
                event.renderer.box(entityBox, (Color)this.withAlpha(color, 0), (Color)color, ShapeMode.Lines, 0);
            }
        }
        if (this.chestBeamMode.get() != ChestBeamMode.NONE) {
            double maxDistSq = Math.pow((Integer)this.range.get() * 16, 2.0);
            SettingColor beamColor = (SettingColor)this.chestBeamColor.get();
            int minY = (Integer)this.chestBeamMinY.get();
            List<BlockPos> chests = this.targets.entrySet().stream().filter(e -> e.getValue() == TargetType.CHEST).map(Map.Entry::getKey).filter(pos -> pos.getSquaredDistance((Position)MinecraftCompat.position((Entity)this.mc.player)) <= maxDistSq).filter(pos -> pos.getY() >= minY).filter(pos -> this.mc.world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)).filter(pos -> !this.mc.world.getBlockState(pos).isAir()).sorted(Comparator.comparingDouble(pos -> pos.getSquaredDistance((Position)MinecraftCompat.position((Entity)this.mc.player)))).toList();
            if (!chests.isEmpty()) {
                if (this.chestBeamMode.get() == ChestBeamMode.NEAREST) {
                    beamsToRender.add(new BeamData(this.createPaddedBox(chests.get(0)), beamColor));
                } else {
                    for (BlockPos pos4 : chests) {
                        beamsToRender.add(new BeamData(this.createPaddedBox(pos4), beamColor));
                    }
                }
            }
        }
        if (((Boolean)this.trackSpawnerMobs.get()).booleanValue() && this.spawnerBeamMode.get() == SpawnerBeamMode.ALL && !this.activeSpawners.isEmpty()) {
            SettingColor activeBeamColor = (SettingColor)this.spawnerBeamColor.get();
            double d = Math.pow((Integer)this.range.get() * 16, 2.0);
            for (BlockPos pos5 : this.activeSpawners) {
                if (!this.mc.world.getChunkManager().isChunkLoaded(pos5.getX() >> 4, pos5.getZ() >> 4) || pos5.getSquaredDistance((Position)MinecraftCompat.position((Entity)this.mc.player)) > d || this.mc.world.getBlockState(pos5).isAir()) continue;
                beamsToRender.add(new BeamData(this.createPaddedBox(pos5), activeBeamColor));
            }
        }
        this.renderBeams(event, beamsToRender);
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
        double beamSize = (double)((Integer)this.beamWidth.get()).intValue() / 100.0;
        double centerX = (anchorBox.minX + anchorBox.maxX) / 2.0;
        double centerZ = (anchorBox.minZ + anchorBox.maxZ) / 2.0;
        int worldBot = this.mc.world.getBottomY();
        int worldTop = worldBot + this.mc.world.getHeight();
        Box beamBox = new Box(centerX - beamSize, (double)worldBot, centerZ - beamSize, centerX + beamSize, (double)worldTop, centerZ + beamSize);
        event.renderer.box(beamBox, (Color)this.withAlpha(color, 80), (Color)color, ShapeMode.Both, 0);
        for (int i = 1; i <= 2; ++i) {
            double exp = beamSize * (double)i * 1.5;
            int alpha = Math.max(4, 30 / i);
            Box bloom = new Box(centerX - beamSize - exp, (double)worldBot, centerZ - beamSize - exp, centerX + beamSize + exp, (double)worldTop, centerZ + beamSize + exp);
            event.renderer.box(bloom, (Color)this.withAlpha(color, alpha), (Color)this.withAlpha(color, 0), ShapeMode.Sides, 0);
        }
    }

    private void renderGuardianBeam(Render3DEvent event, Box anchorBox, SettingColor color) {
        if (this.mc.world == null) {
            return;
        }
        double cx = (anchorBox.minX + anchorBox.maxX) / 2.0;
        double cz = (anchorBox.minZ + anchorBox.maxZ) / 2.0;
        int worldBot = this.mc.world.getBottomY();
        int worldTop = worldBot + this.mc.world.getHeight();
        double radius = (Double)this.guardianBeamRadius.get();
        int strands = (Integer)this.guardianStrands.get();
        double speed = (Double)this.guardianSpinSpeed.get();
        double rotationRad = (double)(System.currentTimeMillis() % (long)(6000.0 / speed)) / (6000.0 / speed) * Math.PI * 2.0;
        RenderCompat.renderGuardianBeam(event, cx, cz, worldBot, worldTop, radius, strands, rotationRad, color, (Integer)this.guardianStrandAlpha.get());
        int coreAlpha = (Integer)this.guardianCoreAlpha.get();
        if (coreAlpha > 0) {
            double coreR = radius * 0.25;
            Box coreBox = new Box(cx - coreR, (double)worldBot, cz - coreR, cx + coreR, (double)worldTop, cz + coreR);
            event.renderer.box(coreBox, (Color)this.withAlpha(color, coreAlpha), (Color)this.withAlpha(color, Math.min(255, coreAlpha + 40)), ShapeMode.Both, 0);
        }
        if (((Boolean)this.guardianGlow.get()).booleanValue()) {
            double glowR = (Double)this.guardianGlowRadius.get();
            for (int ring = 1; ring <= 2; ++ring) {
                double expansion = glowR * (double)ring;
                int alpha = Math.max(4, 22 / ring);
                Box bloomBox = new Box(cx - radius - expansion, (double)worldBot, cz - radius - expansion, cx + radius + expansion, (double)worldTop, cz + radius + expansion);
                event.renderer.box(bloomBox, (Color)this.withAlpha(color, alpha), (Color)this.withAlpha(color, 0), ShapeMode.Sides, 0);
            }
        }
    }

    private void rebuildSpectralRegistry() {
        GlowingRegistry.clear();
        this.spawnerMobGlowingIds.clear();
        if (this.renderMode.get() != RenderMode.SPECTRAL) {
            return;
        }
        if (this.mc.world != null && this.mc.player != null && (((Boolean)this.trackChestMinecarts.get()).booleanValue() || ((Boolean)this.trackAnomalousMinecarts.get()).booleanValue())) {
            int blockRange = (Integer)this.range.get() * 16;
            int worldHeight = this.mc.world.getHeight();
            Box searchBox = new Box(this.mc.player.getBlockPos()).expand((double)blockRange, (double)worldHeight, (double)blockRange);
            for (ChestMinecartEntity minecart : this.mc.world.getEntitiesByClass(ChestMinecartEntity.class, searchBox, e -> true)) {
                TargetType type = this.getMinecartType(minecart);
                if (type == TargetType.DISPLACED_CHEST_MINECART && ((Boolean)this.trackAnomalousMinecarts.get()).booleanValue()) {
                    GlowingRegistry.add(minecart.getId(), this.toArgb((SettingColor)this.displacedMinecartColor.get()));
                    continue;
                }
                if (type == TargetType.MISROTATED_CHEST_MINECART && ((Boolean)this.trackAnomalousMinecarts.get()).booleanValue()) {
                    GlowingRegistry.add(minecart.getId(), this.toArgb((SettingColor)this.misrotatedMinecartColor.get()));
                    continue;
                }
                if (!((Boolean)this.trackChestMinecarts.get()).booleanValue()) continue;
                GlowingRegistry.add(minecart.getId(), this.toArgb((SettingColor)this.chestMinecartColor.get()));
            }
        }
        if (((Boolean)this.trackEndermites.get()).booleanValue()) {
            for (EndermiteEntity e2 : this.endermiteTargets) {
                if (!e2.isAlive()) continue;
                GlowingRegistry.add(e2.getId(), this.toArgb((SettingColor)this.endermiteColor.get()));
            }
        }
        if (((Boolean)this.trackXpOrbs.get()).booleanValue()) {
            for (ExperienceOrbEntity orb : this.xpOrbTargets) {
                if (!orb.isAlive()) continue;
                GlowingRegistry.add(orb.getId(), this.toArgb((SettingColor)this.xpOrbColor.get()));
            }
        }
        if (((Boolean)this.trackSpawnerMobs.get()).booleanValue()) {
            for (MobEntity mob : this.spawnerMobTargets) {
                if (!mob.isAlive()) continue;
                GlowingRegistry.add(mob.getId(), this.toArgb((SettingColor)this.spawnerMobColor.get()));
                this.spawnerMobGlowingIds.add(mob.getId());
            }
        }
    }

    private void renderGlowLayers(Render3DEvent event, Box box, SettingColor color) {
        int layers = (Integer)this.glowLayers.get();
        double spread = (Double)this.glowSpread.get();
        int baseAlpha = (Integer)this.glowBaseAlpha.get();
        for (int i = layers; i >= 1; --i) {
            double expansion = spread * (double)i;
            int layerAlpha = Math.max(4, (int)((double)baseAlpha * (1.0 - (double)(i - 1) / (double)layers)));
            event.renderer.box(box.expand(expansion), (Color)this.withAlpha(color, layerAlpha), (Color)this.withAlpha(color, 0), ShapeMode.Sides, 0);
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

    private boolean performSafetyChecks() {
        boolean hasTotem;
        if (!((Boolean)this.autoDisableOnLowHealth.get()).booleanValue()) {
            return false;
        }
        boolean bl = hasTotem = this.mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) || this.mc.player.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING);
        if (hasTotem && this.mc.player.getHealth() <= (float)((Integer)this.lowHealthThreshold.get() * 2)) {
            this.error("Health is critical (%.1f), disabling to prevent totem pop.", new Object[]{Float.valueOf(this.mc.player.getHealth())});
            this.toggle();
            return true;
        }
        return false;
    }

    private void updateBreakingLogic() {
        if (this.breakDelayTimer > 0) {
            --this.breakDelayTimer;
            if (this.breakDelayTimer == 0) {
                if (this.blockToBreak != null) {
                    Block targetBlock = this.mc.world.getBlockState(this.blockToBreak).getBlock();
                    if (targetBlock == Blocks.CHEST || targetBlock == Blocks.TRAPPED_CHEST || targetBlock == Blocks.SPAWNER || this.isCopperChestBlock(targetBlock)) {
                        this.isBreaking = true;
                        boolean bl = this.isBreakingChest = targetBlock == Blocks.CHEST || targetBlock == Blocks.TRAPPED_CHEST || this.isCopperChestBlock(targetBlock);
                        if (((Boolean)this.silentMode.get()).booleanValue()) {
                            this.previousSlot = MinecraftCompat.selectedSlot(this.mc.player.getInventory());
                        }
                    } else {
                        this.blockToBreak = null;
                    }
                } else if (this.entityToBreak != null) {
                    if (this.entityToBreak instanceof ChestMinecartEntity) {
                        this.isBreakingEntity = true;
                        if (((Boolean)this.silentMode.get()).booleanValue()) {
                            this.previousSlot = MinecraftCompat.selectedSlot(this.mc.player.getInventory());
                        }
                    } else {
                        this.entityToBreak = null;
                    }
                }
            }
        }
        if (this.isBreaking && this.blockToBreak != null && !this.mc.player.isTouchingWater()) {
            boolean done;
            Block currentBreakTarget = this.mc.world.getBlockState(this.blockToBreak).getBlock();
            boolean blockIsNowAir = this.mc.world.getBlockState(this.blockToBreak).isAir();
            boolean bl = done = blockIsNowAir || currentBreakTarget != Blocks.CHEST && currentBreakTarget != Blocks.TRAPPED_CHEST && currentBreakTarget != Blocks.SPAWNER && !this.isCopperChestBlock(currentBreakTarget) || Math.sqrt(this.mc.player.squaredDistanceTo(this.blockToBreak.toCenterPos())) > 6.0;
            if (done) {
                if (this.isBreakingChest && blockIsNowAir && ((Boolean)this.trackChests.get()).booleanValue()) {
                    ++this.brokenChestsCount;
                    this.info("Chests broken: " + this.brokenChestsCount, new Object[0]);
                }
                this.isBreaking = false;
                this.blockToBreak = null;
                this.isBreakingChest = false;
                this.mc.interactionManager.cancelBlockBreaking();
                this.restoreSlot();
            } else {
                if (this.isBreakingChest) {
                    int axeSlot = this.findAxe();
                    if (axeSlot != -1) {
                        this.mc.player.getInventory().setSelectedSlot(axeSlot);
                    }
                } else {
                    int pickaxeSlot = this.findPickaxe();
                    if (pickaxeSlot != -1) {
                        this.mc.player.getInventory().setSelectedSlot(pickaxeSlot);
                    }
                }
                Rotations.rotate((double)Rotations.getYaw((BlockPos)this.blockToBreak), (double)Rotations.getPitch((BlockPos)this.blockToBreak), () -> {
                    this.mc.interactionManager.updateBlockBreakingProgress(this.blockToBreak, Direction.UP);
                    this.mc.player.swingHand(Hand.MAIN_HAND);
                });
            }
        }
        if (this.isBreakingEntity && this.entityToBreak != null && !this.mc.player.isTouchingWater()) {
            boolean gone;
            boolean bl = gone = !(this.entityToBreak instanceof ChestMinecartEntity) || !this.entityToBreak.isAlive() || this.mc.player.distanceTo(this.entityToBreak) > 6.0f;
            if (gone) {
                this.isBreakingEntity = false;
                this.entityToBreak = null;
                this.restoreSlot();
            } else {
                int swordSlot = this.findSword();
                if (swordSlot != -1) {
                    this.mc.player.getInventory().setSelectedSlot(swordSlot);
                }
                if (this.mc.player.getAttackCooldownProgress(0.0f) >= 1.0f) {
                    Rotations.rotate((double)Rotations.getYaw((Entity)this.entityToBreak), (double)Rotations.getPitch((Entity)this.entityToBreak), () -> {
                        this.mc.interactionManager.attackEntity((PlayerEntity)this.mc.player, this.entityToBreak);
                        this.mc.player.swingHand(Hand.MAIN_HAND);
                    });
                }
            }
        }
    }

    private boolean isCopperChestBlock(Block block) {
        String name = Registries.BLOCK.getId(block).getPath();
        return name.contains("copper_chest");
    }

    private void updateContainerLogic() {
        int containerSlots;
        int numSlots;
        if (this.interactTimeoutTimer > 0) {
            --this.interactTimeoutTimer;
            if (this.interactTimeoutTimer == 0 && this.wasAutoOpened && this.mc.currentScreen == null) {
                if (this.lastOpenedContainer != null) {
                    this.checkedContainers.remove(this.lastOpenedContainer);
                }
                if (this.lastOpenedEntity != null) {
                    this.checkedEntityIds.remove(this.lastOpenedEntity.getId());
                }
                this.resetSoftState();
            }
        }
        if (this.silentOpenPending && this.mc.currentScreen instanceof HandledScreen && !(this.mc.currentScreen instanceof InventoryScreen)) {
            HandledScreen silentScreen = (HandledScreen)this.mc.currentScreen;
            numSlots = silentScreen.getScreenHandler().slots.size();
            containerSlots = Math.max(0, numSlots - 36);
            if (containerSlots > 0) {
                boolean retriesExhausted;
                boolean anyNonEmpty = false;
                for (int i = 0; i < containerSlots; ++i) {
                    if (((Slot)silentScreen.getScreenHandler().slots.get(i)).getStack().isEmpty()) continue;
                    anyNonEmpty = true;
                    break;
                }
                boolean bl = retriesExhausted = this.silentSlotReadRetryTimer >= 5;
                if (anyNonEmpty || retriesExhausted) {
                    this.silentFoundWhitelisted = false;
                    for (int i = 0; i < containerSlots; ++i) {
                        Item item = ((Slot)silentScreen.getScreenHandler().slots.get(i)).getStack().getItem();
                        if (!((List)this.whitelistedItems.get()).contains(item)) continue;
                        this.silentFoundWhitelisted = true;
                        break;
                    }
                    this.pendingBreakCheck = true;
                    this.mc.player.closeHandledScreen();
                    this.silentOpenPending = false;
                    this.silentSlotReadRetryTimer = 0;
                    return;
                }
                ++this.silentSlotReadRetryTimer;
                return;
            }
        }
        if (this.pendingBreakCheck && this.mc.currentScreen == null && !this.silentOpenPending) {
            this.pendingBreakCheck = false;
            this.wasAutoOpened = false;
            this.hasPlayedSoundForCurrentScreen = false;
            if (!this.silentFoundWhitelisted) {
                if (((Boolean)this.autoBreak.get()).booleanValue()) {
                    if (this.lastOpenedContainer != null) {
                        this.blockToBreak = this.lastOpenedContainer;
                        this.removeNeighborFromChecked(this.lastOpenedContainer);
                        this.breakDelayTimer = this.getRandomizedDelay((Integer)this.breakDelay.get());
                    } else if (this.lastOpenedEntity != null) {
                        this.entityToBreak = this.lastOpenedEntity;
                        this.breakDelayTimer = this.getRandomizedDelay((Integer)this.breakDelay.get());
                    }
                }
            } else {
                this.mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
            }
            return;
        }
        if (this.mc.currentScreen instanceof HandledScreen && !(this.mc.currentScreen instanceof InventoryScreen)) {
            if (!this.wasAutoOpened) {
                return;
            }
            if (this.lastOpenedContainer == null && this.lastOpenedEntity == null) {
                return;
            }
            if (this.lastOpenedEntity != null && !(this.lastOpenedEntity instanceof ChestMinecartEntity)) {
                return;
            }
            HandledScreen screen = (HandledScreen)this.mc.currentScreen;
            numSlots = screen.getScreenHandler().slots.size();
            containerSlots = Math.max(0, numSlots - 36);
            if (containerSlots > 0) {
                boolean found = false;
                for (int i = 0; i < containerSlots; ++i) {
                    if (!((List)this.whitelistedItems.get()).contains(((Slot)screen.getScreenHandler().slots.get(i)).getStack().getItem())) continue;
                    found = true;
                    break;
                }
                if (!found) {
                    this.mc.player.closeHandledScreen();
                    this.wasAutoOpened = false;
                    if (((Boolean)this.autoBreak.get()).booleanValue()) {
                        if (this.lastOpenedContainer != null) {
                            this.blockToBreak = this.lastOpenedContainer;
                            this.removeNeighborFromChecked(this.lastOpenedContainer);
                            this.breakDelayTimer = this.getRandomizedDelay((Integer)this.breakDelay.get());
                        } else if (this.lastOpenedEntity != null) {
                            this.entityToBreak = this.lastOpenedEntity;
                            this.breakDelayTimer = this.getRandomizedDelay((Integer)this.breakDelay.get());
                        }
                    }
                } else {
                    this.wasAutoOpened = false;
                    if (!this.hasPlayedSoundForCurrentScreen) {
                        boolean isChestOrMinecart;
                        boolean bl = isChestOrMinecart = this.lastOpenedEntity != null || this.lastOpenedContainer != null && (this.mc.world.getBlockState(this.lastOpenedContainer).getBlock() == Blocks.CHEST || this.mc.world.getBlockState(this.lastOpenedContainer).getBlock() == Blocks.TRAPPED_CHEST || this.isCopperChestBlock(this.mc.world.getBlockState(this.lastOpenedContainer).getBlock()));
                        if (isChestOrMinecart) {
                            ++this.lootFoundCount;
                            this.mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
                            this.hasPlayedSoundForCurrentScreen = true;
                        }
                    }
                }
            }
        } else if (!(this.mc.currentScreen != null || this.isBreaking || this.isBreakingEntity || this.breakDelayTimer != 0 || this.pendingBreakCheck || this.silentOpenPending || this.wasAutoOpened)) {
            this.hasPlayedSoundForCurrentScreen = false;
            if (((Boolean)this.autoOpen.get()).booleanValue() || ((Boolean)this.autoBreakSpawners.get()).booleanValue()) {
                if (((Boolean)this.prioritizeSpawners.get()).booleanValue() && ((Boolean)this.autoBreakSpawners.get()).booleanValue() && this.isSpawnerInBreakRange()) {
                    if (this.runSpawnerCheck()) {
                        return;
                    }
                    if (((Boolean)this.autoOpen.get()).booleanValue() && this.runMinecartCheck()) {
                        return;
                    }
                    if (((Boolean)this.autoOpen.get()).booleanValue() && this.runChestCheck()) {
                        return;
                    }
                } else {
                    if (((Boolean)this.autoOpen.get()).booleanValue() && this.runMinecartCheck()) {
                        return;
                    }
                    if (((Boolean)this.autoOpen.get()).booleanValue() && this.runChestCheck()) {
                        return;
                    }
                    if (((Boolean)this.autoBreakSpawners.get()).booleanValue() && this.runSpawnerCheck()) {
                        return;
                    }
                }
            }
        }
    }

    private void updateScanningLogic() {
        if (this.mc.world.getRegistryKey() == null) {
            return;
        }
        if (this.dimensionChangeCooldown > 0) {
            --this.dimensionChangeCooldown;
            return;
        }
        String currDim = this.mc.world.getRegistryKey().getValue().toString();
        if (!currDim.equals(this.lastDimension)) {
            this.dimensionChangeCooldown = 40;
            this.lastDimension = currDim;
            this.resetScanningState();
            return;
        }
        BlockPos playerPos = this.mc.player.getBlockPos();
        int centerChunkX = playerPos.getX() >> 4;
        int centerChunkZ = playerPos.getZ() >> 4;
        this.cleanupDistantTargets(playerPos);
        this.scanChestMinecarts();
        this.pruneBlockTargets();
        this.scanNewChunks(centerChunkX, centerChunkZ);
        this.scanEndermites();
        this.scanXpOrbs();
        this.scanSpawnerTorches();
        this.scanSpawnerMobs();
        this.pruneCheckedEntityIds();
        this.pruneCheckedContainers();
    }

    private boolean isSpawnerInBreakRange() {
        double rangeSq = Math.pow(((Integer)this.spawnerBreakRange.get()).intValue(), 2.0);
        for (Map.Entry<BlockPos, TargetType> entry : this.targets.entrySet()) {
            if (entry.getValue() != TargetType.SPAWNER || !(entry.getKey().getSquaredDistance((Position)MinecraftCompat.position((Entity)this.mc.player)) <= rangeSq)) continue;
            return true;
        }
        return false;
    }

    private boolean runSpawnerCheck() {
        if (!((Boolean)this.autoBreakSpawners.get()).booleanValue() || this.areMobsNearby()) {
            return false;
        }
        BlockPos bestPos = null;
        double minDistSq = Double.MAX_VALUE;
        double rangeSq = Math.pow(((Integer)this.spawnerBreakRange.get()).intValue(), 2.0);
        for (Map.Entry<BlockPos, TargetType> entry : this.targets.entrySet()) {
            double distSq;
            if (entry.getValue() != TargetType.SPAWNER || !((distSq = entry.getKey().getSquaredDistance((Position)MinecraftCompat.position((Entity)this.mc.player))) <= rangeSq) || !(distSq < minDistSq)) continue;
            minDistSq = distSq;
            bestPos = entry.getKey();
        }
        if (bestPos == null) {
            return false;
        }
        this.blockToBreak = bestPos;
        this.breakDelayTimer = this.getRandomizedDelay((Integer)this.spawnerBreakDelay.get());
        return true;
    }

    private boolean areMobsNearby() {
        if (this.mc.player == null || this.mc.world == null) {
            return false;
        }
        double radius = ((Integer)this.spawnerBreakRange.get()).intValue();
        return !this.mc.world.getEntitiesByClass(HostileEntity.class, new Box(this.mc.player.getBlockPos()).expand(radius), Entity::isAlive).isEmpty();
    }

    private boolean runMinecartCheck() {
        if (!((Boolean)this.trackChestMinecarts.get()).booleanValue() && !((Boolean)this.trackAnomalousMinecarts.get()).booleanValue()) {
            return false;
        }
        List minecarts = this.mc.world.getEntitiesByClass(ChestMinecartEntity.class, new Box(this.mc.player.getBlockPos()).expand(4.5), e -> !this.checkedEntityIds.contains(e.getId()));
        if (minecarts.isEmpty()) {
            return false;
        }
        minecarts.sort(Comparator.comparingDouble(e -> this.mc.player.squaredDistanceTo((Entity)e)));
        ChestMinecartEntity cart = (ChestMinecartEntity)minecarts.get(0);
        if ((double)this.mc.player.distanceTo((Entity)cart) > 4.5) {
            return false;
        }
        this.lastOpenedEntity = cart;
        this.lastOpenedContainer = null;
        this.checkedEntityIds.add(cart.getId());
        this.wasAutoOpened = true;
        this.interactTimeoutTimer = 20;
        Rotations.rotate((double)Rotations.getYaw((Entity)cart), (double)Rotations.getPitch((Entity)cart), () -> {
            this.mc.interactionManager.interactEntity((PlayerEntity)this.mc.player, (Entity)cart, Hand.MAIN_HAND);
            this.mc.player.swingHand(Hand.MAIN_HAND);
        });
        return true;
    }

    private boolean runChestCheck() {
        if (!((Boolean)this.trackChests.get()).booleanValue()) {
            return false;
        }
        List<BlockPos> nearbyChests = this.targets.entrySet().stream().filter(e -> e.getValue() == TargetType.CHEST).map(Map.Entry::getKey).filter(pos -> !this.checkedContainers.contains(pos)).filter(pos -> Math.sqrt(pos.getSquaredDistance((Position)MinecraftCompat.position((Entity)this.mc.player))) <= 4.5).sorted(Comparator.comparingDouble(pos -> pos.getSquaredDistance((Position)MinecraftCompat.position((Entity)this.mc.player)))).toList();
        if (nearbyChests.isEmpty()) {
            return false;
        }
        BlockPos pos2 = nearbyChests.get(0);
        Block block = this.mc.world.getBlockState(pos2).getBlock();
        this.checkedContainers.add(pos2);
        if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST || this.isCopperChestBlock(block)) {
            for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                BlockPos neighbor = pos2.offset(dir);
                if (this.mc.world.getBlockState(neighbor).getBlock() != block) continue;
                this.checkedContainers.add(neighbor);
                break;
            }
        }
        this.lastOpenedContainer = pos2;
        this.lastOpenedEntity = null;
        this.wasAutoOpened = true;
        this.interactTimeoutTimer = 20;
        Rotations.rotate((double)Rotations.getYaw((BlockPos)pos2), (double)Rotations.getPitch((BlockPos)pos2), () -> {
            BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter((Vec3i)pos2), Direction.UP, pos2, false);
            this.mc.interactionManager.interactBlock(this.mc.player, Hand.MAIN_HAND, hit);
            this.mc.player.swingHand(Hand.MAIN_HAND);
        });
        return true;
    }

    private void resetScanningState() {
        this.targets.clear();
        this.scannedChunks.clear();
        this.checkedContainers.clear();
        this.checkedEntityIds.clear();
        this.notifiedAnomalousMinecarts.clear();
        GlowingRegistry.clear();
        this.activeSpawners.clear();
    }

    private void scanEndermites() {
        this.endermiteTargets.clear();
        if (!((Boolean)this.trackEndermites.get()).booleanValue() || this.mc.world == null || this.mc.player == null) {
            this.notifiedEndermites.clear();
            return;
        }
        if (!this.mc.world.getRegistryKey().getValue().toString().equals("minecraft:overworld")) {
            this.notifiedEndermites.clear();
            return;
        }
        boolean isSpectral = this.renderMode.get() == RenderMode.SPECTRAL;
        int blockRange = (Integer)this.range.get() * 16;
        Box searchBox = new Box(this.mc.player.getBlockPos()).expand((double)blockRange);
        HashSet<Integer> currentIds = new HashSet<Integer>();
        for (EndermiteEntity endermite : this.mc.world.getEntitiesByClass(EndermiteEntity.class, searchBox, e -> true)) {
            this.endermiteTargets.add(endermite);
            currentIds.add(endermite.getId());
            if (isSpectral) {
                GlowingRegistry.add(endermite.getId(), this.toArgb((SettingColor)this.endermiteColor.get()));
            } else {
                GlowingRegistry.remove(endermite.getId());
            }
            if (!this.notifiedEndermites.add(endermite.getId())) continue;
            this.info("Endermite Detected, Beam created", new Object[0]);
            this.mc.player.playSound(SoundEvents.ENTITY_ENDERMITE_AMBIENT, 1.0f, 1.0f);
        }
        this.notifiedEndermites.retainAll(currentIds);
    }

    private void scanXpOrbs() {
        this.xpOrbTargets.clear();
        if (!((Boolean)this.trackXpOrbs.get()).booleanValue() || this.mc.world == null || this.mc.player == null) {
            return;
        }
        boolean isSpectral = this.renderMode.get() == RenderMode.SPECTRAL;
        int blockRange = (Integer)this.range.get() * 16;
        Box searchBox = new Box(this.mc.player.getBlockPos()).expand((double)blockRange);
        for (ExperienceOrbEntity orb : this.mc.world.getEntitiesByClass(ExperienceOrbEntity.class, searchBox, e -> true)) {
            this.xpOrbTargets.add(orb);
            if (isSpectral) {
                GlowingRegistry.add(orb.getId(), this.toArgb((SettingColor)this.xpOrbColor.get()));
                continue;
            }
            GlowingRegistry.remove(orb.getId());
        }
    }

    private void scanSpawnerTorches() {
        this.spawnerTorches.clear();
        if (!((Boolean)this.trackSpawners.get()).booleanValue() || !((Boolean)this.highlightSpawnerTorches.get()).booleanValue()) {
            return;
        }
        for (Map.Entry<BlockPos, TargetType> entry : this.targets.entrySet()) {
            if (entry.getValue() != TargetType.SPAWNER) continue;
            BlockPos spawnerPos = entry.getKey();
            if (!this.mc.world.getChunkManager().isChunkLoaded(spawnerPos.getX() >> 4, spawnerPos.getZ() >> 4)) continue;
            for (int x = -5; x <= 5; ++x) {
                for (int y = -5; y <= 5; ++y) {
                    for (int z = -5; z <= 5; ++z) {
                        BlockPos pos = spawnerPos.add(x, y, z);
                        Block b = this.mc.world.getBlockState(pos).getBlock();
                        if (b != Blocks.TORCH && b != Blocks.WALL_TORCH && b != Blocks.SOUL_TORCH && b != Blocks.SOUL_WALL_TORCH) continue;
                        this.spawnerTorches.add(pos);
                    }
                }
            }
        }
    }

    private void scanSpawnerMobs() {
        this.spawnerMobTargets.clear();
        if (!((Boolean)this.trackSpawnerMobs.get()).booleanValue() || this.mc.world == null || this.mc.player == null) {
            this.notifiedSpawnerMobs.clear();
            this.activeSpawners.clear();
            for (Integer id : this.spawnerMobGlowingIds) {
                GlowingRegistry.remove(id);
            }
            this.spawnerMobGlowingIds.clear();
            return;
        }
        boolean isSpectral = this.renderMode.get() == RenderMode.SPECTRAL;
        HashSet<Integer> currentIds = new HashSet<Integer>();
        HashSet<BlockPos> spawnerPositions = new HashSet<BlockPos>();
        for (Map.Entry<BlockPos, TargetType> entry : this.targets.entrySet()) {
            if (entry.getValue() != TargetType.SPAWNER) continue;
            spawnerPositions.add(entry.getKey());
        }
        HashSet<Integer> newGlowingIds = new HashSet<Integer>();
        HashSet<BlockPos> newActiveSpawners = new HashSet<BlockPos>();
        for (BlockPos spawnerPos : spawnerPositions) {
            Box searchBox = new Box(spawnerPos).expand(5.0);
            boolean hasMobs = false;
            for (MobEntity mob : this.mc.world.getEntitiesByClass(MobEntity.class, searchBox, e -> true)) {
                if (!(spawnerPos.getSquaredDistance((Position)MinecraftCompat.position((Entity)mob)) <= 25.0)) continue;
                this.spawnerMobTargets.add(mob);
                currentIds.add(mob.getId());
                hasMobs = true;
                if (isSpectral) {
                    GlowingRegistry.add(mob.getId(), this.toArgb((SettingColor)this.spawnerMobColor.get()));
                    newGlowingIds.add(mob.getId());
                }
                if (!this.notifiedSpawnerMobs.add(mob.getId())) continue;
                this.info("\u00a7cMob activity detected near a spawner!", new Object[0]);
            }
            if (!hasMobs) continue;
            boolean hasChestNearby = false;
            double chestRadiusSq = Math.pow((Double)this.spawnerChestRadius.get(), 2.0);
            for (Map.Entry<BlockPos, TargetType> targetEntry : this.targets.entrySet()) {
                if (targetEntry.getValue() != TargetType.CHEST || !(spawnerPos.getSquaredDistance((Vec3i)targetEntry.getKey()) <= chestRadiusSq)) continue;
                hasChestNearby = true;
                break;
            }
            if (!hasChestNearby) continue;
            newActiveSpawners.add(spawnerPos);
        }
        if (!newActiveSpawners.isEmpty()) {
            if (this.spawnerActionBarCooldown <= 0) {
                MutableText message = Text.literal((String)"\u26a0 Active Spawner Detected!").formatted(new Formatting[]{Formatting.RED, Formatting.BOLD});
                this.mc.player.sendMessage((Text)message, true);
                float volume = ((Double)this.spawnerAlertVolume.get()).floatValue();
                this.mc.player.playSound((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), volume, 0.5f);
                this.spawnerActionBarCooldown = 60;
            } else {
                --this.spawnerActionBarCooldown;
            }
        } else {
            this.spawnerActionBarCooldown = 0;
        }
        this.notifiedSpawnerMobs.retainAll(currentIds);
        this.activeSpawners.clear();
        this.activeSpawners.addAll(newActiveSpawners);
        if (isSpectral) {
            for (Integer id : this.spawnerMobGlowingIds) {
                if (newGlowingIds.contains(id)) continue;
                GlowingRegistry.remove(id);
            }
            this.spawnerMobGlowingIds.clear();
            this.spawnerMobGlowingIds.addAll(newGlowingIds);
        } else {
            for (Integer id : this.spawnerMobGlowingIds) {
                GlowingRegistry.remove(id);
            }
            this.spawnerMobGlowingIds.clear();
        }
    }

    private void scanNewChunks(int centerChunkX, int centerChunkZ) {
        int r = (Integer)this.range.get();
        int rSq = r * r;
        this.scannedChunks.removeIf(cp -> {
            int dx = cp.x - centerChunkX;
            int dz = cp.z - centerChunkZ;
            return dx * dx + dz * dz > rSq;
        });
        int chunksScanned = 0;
        int limit = 10;
        block0: for (int d = 0; d <= r; ++d) {
            int minX = -d;
            int maxX = d;
            int minZ = -d;
            int maxZ = d;
            for (int x = minX; x <= maxX; ++x) {
                if (this.processChunk(centerChunkX + x, centerChunkZ + minZ, rSq, centerChunkX, centerChunkZ)) {
                    ++chunksScanned;
                }
                if (chunksScanned >= limit) break block0;
                if (minZ == maxZ) continue;
                if (this.processChunk(centerChunkX + x, centerChunkZ + maxZ, rSq, centerChunkX, centerChunkZ)) {
                    ++chunksScanned;
                }
                if (chunksScanned >= limit) break block0;
            }
            for (int z = minZ + 1; z < maxZ; ++z) {
                if (this.processChunk(centerChunkX + minX, centerChunkZ + z, rSq, centerChunkX, centerChunkZ)) {
                    ++chunksScanned;
                }
                if (chunksScanned >= limit) break block0;
                if (minX == maxX) continue;
                if (this.processChunk(centerChunkX + maxX, centerChunkZ + z, rSq, centerChunkX, centerChunkZ)) {
                    ++chunksScanned;
                }
                if (chunksScanned >= limit) break block0;
            }
        }
    }

    private boolean processChunk(int cx, int cz, int rSq, int centerChunkX, int centerChunkZ) {
        int dx = cx - centerChunkX;
        int dz = cz - centerChunkZ;
        if (dx * dx + dz * dz > rSq) {
            return false;
        }
        ChunkPos cp = new ChunkPos(cx, cz);
        if (this.scannedChunks.contains(cp)) {
            return false;
        }
        if (!this.mc.world.getChunkManager().isChunkLoaded(cx, cz)) {
            return false;
        }
        this.scanChunk(this.mc.world.getChunk(cx, cz));
        this.scanBlockEntitiesInChunk(this.mc.world.getChunk(cx, cz));
        this.scannedChunks.add(cp);
        return true;
    }

    private void scanChunk(WorldChunk chunk) {
        if (this.mc.world == null) {
            return;
        }
        boolean isOverworld = "minecraft:overworld".equals(this.lastDimension);
        boolean doCustomBlocks = (Boolean)this.scanCustomBlocks.get() != false && !((List)this.filterBlocks.get()).isEmpty() && isOverworld;
        boolean doMisrotated = (Boolean)this.trackMisrotatedDeepslate.get() != false && isOverworld;
        boolean doLowY = (Boolean)this.trackLowYStoneDirt.get();
        if (!(doCustomBlocks || doMisrotated || doLowY)) {
            return;
        }
        int maxY = (Integer)this.dungeonYLevel.get();
        List filter = doCustomBlocks ? (List)this.filterBlocks.get() : List.of();
        ChunkSection[] sections = chunk.getSectionArray();
        ChunkPos currentChunkPos = chunk.getPos();
        for (int i = 0; i < sections.length; ++i) {
            ChunkSection section = sections[i];
            if (section == null || section.isEmpty()) continue;
            int sectionY = chunk.getBottomSectionCoord() + i;
            int sectionMinY = sectionY * 16;
            int sectionMaxY = sectionMinY + 16;
            if (sectionMinY > maxY) continue;
            for (int x = 0; x < 16; ++x) {
                for (int y = 0; y < 16; ++y) {
                    int worldY = sectionMinY + y;
                    if (worldY > maxY) continue;
                    for (int z = 0; z < 16; ++z) {
                        BlockState state = section.getBlockState(x, y, z);
                        Block block = state.getBlock();
                        BlockPos blockPos = new BlockPos((currentChunkPos.x << 4) + x, worldY, (currentChunkPos.z << 4) + z);
                        if (doCustomBlocks && filter.contains(block)) {
                            this.targets.put(blockPos, TargetType.CUSTOM_BLOCK);
                        }
                        if (doMisrotated && block == Blocks.DEEPSLATE && state.contains((Property)Properties.AXIS) && state.get((Property)Properties.AXIS) != Direction.Axis.Y) {
                            this.targets.put(blockPos, TargetType.MISROTATED_DEEPSLATE);
                        }
                        if (!doLowY || worldY >= (Integer)this.lowYLevel.get() || block != Blocks.STONE && block != Blocks.DIRT) continue;
                        this.targets.put(blockPos, TargetType.LOW_Y_STONE_DIRT);
                    }
                }
            }
        }
    }

    private void scanBlockEntitiesInChunk(WorldChunk chunk) {
        int maxY = (Integer)this.dungeonYLevel.get();
        for (BlockEntity be : chunk.getBlockEntities().values()) {
            Block block;
            BlockPos pos = be.getPos();
            if (pos.getY() > maxY) continue;
            if ((((Boolean)this.trackSpawners.get()).booleanValue() || ((Boolean)this.autoBreakSpawners.get()).booleanValue()) && be instanceof MobSpawnerBlockEntity) {
                this.targets.put(pos, TargetType.SPAWNER);
                continue;
            }
            if (!((Boolean)this.trackChests.get()).booleanValue() || (block = this.mc.world.getBlockState(pos).getBlock()) != Blocks.CHEST && block != Blocks.TRAPPED_CHEST && !this.isCopperChestBlock(block)) continue;
            this.targets.put(pos, TargetType.CHEST);
        }
    }

    private TargetType getMinecartType(ChestMinecartEntity cart) {
        boolean isMisrotated;
        Vec3d exactPos = MinecraftCompat.position((Entity)cart);
        BlockPos blockPos = cart.getBlockPos();
        for (int x = -1; x <= 1; ++x) {
            for (int y = -1; y <= 1; ++y) {
                for (int z = -1; z <= 1; ++z) {
                    FluidState fluidState = this.mc.world.getFluidState(blockPos.add(x, y, z));
                    if (!fluidState.isOf((Fluid)Fluids.FLOWING_WATER)) continue;
                    return TargetType.CHEST_MINECART;
                }
            }
        }
        boolean isDisplaced = false;
        BlockState stateAtPos = this.mc.world.getBlockState(blockPos);
        if (!(stateAtPos.isAir() || stateAtPos.getCollisionShape((BlockView)this.mc.world, blockPos).isEmpty() || stateAtPos.getBlock() instanceof AbstractRailBlock)) {
            isDisplaced = true;
        } else {
            double closestCenterX = (double)blockPos.getX() + 0.5;
            double closestCenterZ = (double)blockPos.getZ() + 0.5;
            double offsetX = Math.abs(exactPos.x - closestCenterX);
            double offsetZ = Math.abs(exactPos.z - closestCenterZ);
            if (offsetX > 0.1 || offsetZ > 0.1) {
                isDisplaced = true;
            }
            if (!isDisplaced) {
                boolean hasRail = false;
                for (int y = 0; y >= -1; --y) {
                    if (!(this.mc.world.getBlockState(blockPos.add(0, y, 0)).getBlock() instanceof AbstractRailBlock)) continue;
                    hasRail = true;
                    break;
                }
                if (!hasRail) {
                    isDisplaced = true;
                }
            }
        }
        if (isDisplaced) {
            return TargetType.DISPLACED_CHEST_MINECART;
        }
        float yaw = (cart.getYaw() % 360.0f + 360.0f) % 360.0f;
        float remainder = yaw % 90.0f;
        boolean bl = isMisrotated = remainder > 5.0f && remainder < 85.0f;
        if (isMisrotated) {
            return TargetType.MISROTATED_CHEST_MINECART;
        }
        return TargetType.CHEST_MINECART;
    }

    private void scanChestMinecarts() {
        if (!((Boolean)this.trackChestMinecarts.get()).booleanValue() && !((Boolean)this.trackAnomalousMinecarts.get()).booleanValue()) {
            return;
        }
        boolean isSpectral = this.renderMode.get() == RenderMode.SPECTRAL;
        int blockRange = (Integer)this.range.get() * 16;
        int worldHeight = this.mc.world.getHeight();
        Box searchBox = new Box(this.mc.player.getBlockPos()).expand((double)blockRange, (double)worldHeight, (double)blockRange);
        HashSet<BlockPos> currentPositions = new HashSet<BlockPos>();
        for (ChestMinecartEntity minecart : this.mc.world.getEntitiesByClass(ChestMinecartEntity.class, searchBox, entity -> true)) {
            BlockPos pos = minecart.getBlockPos();
            currentPositions.add(pos);
            TargetType type = this.getMinecartType(minecart);
            TargetType targetType = null;
            int color = 0;
            if (type == TargetType.DISPLACED_CHEST_MINECART && ((Boolean)this.trackAnomalousMinecarts.get()).booleanValue()) {
                targetType = TargetType.DISPLACED_CHEST_MINECART;
                color = this.toArgb((SettingColor)this.displacedMinecartColor.get());
            } else if (type == TargetType.MISROTATED_CHEST_MINECART && ((Boolean)this.trackAnomalousMinecarts.get()).booleanValue()) {
                targetType = TargetType.MISROTATED_CHEST_MINECART;
                color = this.toArgb((SettingColor)this.misrotatedMinecartColor.get());
            } else if (((Boolean)this.trackChestMinecarts.get()).booleanValue()) {
                targetType = TargetType.CHEST_MINECART;
                color = this.toArgb((SettingColor)this.chestMinecartColor.get());
            }
            if (targetType == null) continue;
            this.targets.put(pos, targetType);
            if (isSpectral) {
                GlowingRegistry.add(minecart.getId(), color);
            } else {
                GlowingRegistry.remove(minecart.getId());
            }
            if (targetType != TargetType.DISPLACED_CHEST_MINECART && targetType != TargetType.MISROTATED_CHEST_MINECART || !this.notifiedAnomalousMinecarts.add(minecart.getId())) continue;
            if (targetType == TargetType.DISPLACED_CHEST_MINECART) {
                this.info("\u00a7bDisplaced minecart detected!", new Object[0]);
            } else {
                this.info("\u00a75Misrotated minecart detected!", new Object[0]);
            }
            this.mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 0.5f);
        }
        this.targets.entrySet().removeIf(entry -> (entry.getValue() == TargetType.CHEST_MINECART || entry.getValue() == TargetType.MISROTATED_CHEST_MINECART || entry.getValue() == TargetType.DISPLACED_CHEST_MINECART) && !currentPositions.contains(entry.getKey()));
    }

    private void pruneBlockTargets() {
        if (this.mc.world == null || this.mc.player == null) {
            return;
        }
        HashSet<BlockPos> toRemove = new HashSet<BlockPos>();
        HashSet<ChunkPos> chunksToRescan = new HashSet<ChunkPos>();
        for (Map.Entry<BlockPos, TargetType> entry : this.targets.entrySet()) {
            TargetType type = entry.getValue();
            if (type == TargetType.CHEST_MINECART || type == TargetType.MISROTATED_CHEST_MINECART || type == TargetType.DISPLACED_CHEST_MINECART) continue;
            BlockPos pos = entry.getKey();
            int chunkX = pos.getX() >> 4;
            int chunkZ = pos.getZ() >> 4;
            if (this.mc.world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) {
                Block currentBlock = this.mc.world.getBlockState(pos).getBlock();
                if (!this.mc.world.getBlockState(pos).isAir() && this.validateBlockType(currentBlock, type)) continue;
                toRemove.add(pos);
                continue;
            }
            chunksToRescan.add(new ChunkPos(chunkX, chunkZ));
        }
        for (BlockPos pos : toRemove) {
            this.targets.remove(pos);
        }
        if (!chunksToRescan.isEmpty()) {
            this.scannedChunks.removeAll(chunksToRescan);
        }
    }

    private void pruneCheckedEntityIds() {
        if (this.checkedEntityIds.isEmpty() && this.notifiedAnomalousMinecarts.isEmpty()) {
            return;
        }
        HashSet<Integer> liveIds = new HashSet<Integer>();
        for (ChestMinecartEntity e : this.mc.world.getEntitiesByClass(ChestMinecartEntity.class, new Box(this.mc.player.getBlockPos()).expand((double)((Integer)this.range.get() * 16)), Entity::isAlive)) {
            liveIds.add(e.getId());
        }
        this.checkedEntityIds.retainAll(liveIds);
        this.notifiedAnomalousMinecarts.retainAll(liveIds);
    }

    private void pruneCheckedContainers() {
        if (this.checkedContainers.isEmpty()) {
            return;
        }
        this.checkedContainers.removeIf(pos -> !this.targets.containsKey(pos));
    }

    private void cleanupDistantTargets(BlockPos playerPos) {
        int cleanupRangeSq = (int)Math.pow((Integer)this.range.get() * 16 + 32, 2.0);
        this.targets.entrySet().removeIf(entry -> {
            double dz;
            BlockPos pos = (BlockPos)entry.getKey();
            double dx = pos.getX() - playerPos.getX();
            if (dx * dx + (dz = (double)(pos.getZ() - playerPos.getZ())) * dz > (double)cleanupRangeSq) {
                this.scannedChunks.remove(new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4));
                return true;
            }
            return false;
        });
    }

    private void removeNeighborFromChecked(BlockPos pos) {
        if (pos == null || this.mc.world == null) {
            return;
        }
        Block block = this.mc.world.getBlockState(pos).getBlock();
        if (block != Blocks.CHEST && block != Blocks.TRAPPED_CHEST && !this.isCopperChestBlock(block)) {
            return;
        }
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            BlockPos neighbor = pos.offset(dir);
            if (this.mc.world.getBlockState(neighbor).getBlock() != block) continue;
            this.checkedContainers.remove(neighbor);
            break;
        }
    }

    private Box getMinecartChestBox(ChestMinecartEntity minecart) {
        Box entityBox = minecart.getBoundingBox();
        double chestSize = 0.875;
        double xPadding = (entityBox.getLengthX() - chestSize) / 2.0;
        double zPadding = (entityBox.getLengthZ() - chestSize) / 2.0;
        double chestHeight = 0.625;
        double minY = entityBox.maxY - chestHeight;
        return new Box(entityBox.minX + xPadding, minY, entityBox.minZ + zPadding, entityBox.maxX - xPadding, entityBox.maxY, entityBox.maxZ - zPadding);
    }

    private Box createPaddedBox(BlockPos pos) {
        return new Box((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), (double)pos.getX() + 1.0, (double)pos.getY() + 1.0, (double)pos.getZ() + 1.0);
    }

    private SettingColor withAlpha(SettingColor color, int alpha) {
        return new SettingColor(color.r, color.g, color.b, Math.min(255, Math.max(0, alpha)));
    }

    private int toArgb(SettingColor c) {
        return c.a << 24 | c.r << 16 | c.g << 8 | c.b;
    }

    private boolean validateBlockType(Block block, TargetType type) {
        return switch (type.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (block == Blocks.SPAWNER) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST || this.isCopperChestBlock(block)) {
                    yield true;
                }
                yield false;
            }
            case 2, 3, 4 -> true;
            case 5 -> ((List)this.filterBlocks.get()).contains(block);
            case 6 -> {
                if (block == Blocks.DEEPSLATE) {
                    yield true;
                }
                yield false;
            }
            case 7 -> block == Blocks.STONE || block == Blocks.DIRT;
        };
    }

    private SettingColor getColor(TargetType type) {
        return switch (type.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (((Boolean)this.trackSpawners.get()).booleanValue()) {
                    yield (SettingColor)this.spawnerColor.get();
                }
                yield null;
            }
            case 1 -> (SettingColor)this.chestColor.get();
            case 2 -> (SettingColor)this.chestMinecartColor.get();
            case 3 -> (SettingColor)this.misrotatedMinecartColor.get();
            case 4 -> (SettingColor)this.displacedMinecartColor.get();
            case 5 -> (SettingColor)this.customBlockColor.get();
            case 6 -> (SettingColor)this.misrotatedDeepslateColor.get();
            case 7 -> (SettingColor)this.lowYStoneDirtColor.get();
        };
    }

    private void resetSoftState() {
        this.wasAutoOpened = false;
        this.silentOpenPending = false;
        this.silentFoundWhitelisted = false;
        this.pendingBreakCheck = false;
        this.silentSlotReadRetryTimer = 0;
        this.interactTimeoutTimer = 0;
        this.lastOpenedContainer = null;
        this.lastOpenedEntity = null;
        this.hasPlayedSoundForCurrentScreen = false;
    }

    private void restoreSlot() {
        if (((Boolean)this.silentMode.get()).booleanValue() && this.previousSlot >= 0 && this.mc.player != null) {
            this.mc.player.getInventory().setSelectedSlot(this.previousSlot);
            this.previousSlot = -1;
        }
    }

    private int findAxe() {
        for (int i = 0; i < 9; ++i) {
            if (!this.mc.player.getInventory().getStack(i).isIn(ItemTags.AXES)) continue;
            return i;
        }
        return -1;
    }

    private int findPickaxe() {
        for (int i = 0; i < 9; ++i) {
            if (!this.mc.player.getInventory().getStack(i).isIn(ItemTags.PICKAXES)) continue;
            return i;
        }
        return -1;
    }

    private int findSword() {
        for (int i = 0; i < 9; ++i) {
            if (!this.mc.player.getInventory().getStack(i).isIn(ItemTags.SWORDS)) continue;
            return i;
        }
        return -1;
    }

    private int getRandomizedDelay(int baseDelay) {
        if (baseDelay <= 0) {
            return 1;
        }
        return (int)Math.max(1L, Math.round((double)baseDelay * (1.0 + (Math.random() - 0.5) * 0.8)));
    }

    public int getTotalTargets() {
        if (this.mc.player == null || this.mc.world == null) {
            return 0;
        }
        double rangeSq = Math.pow((double)((Integer)this.range.get()).intValue() * 16.0, 2.0);
        int count = 0;
        for (Map.Entry<BlockPos, TargetType> entry : this.targets.entrySet()) {
            Block currentBlock;
            double dz;
            BlockPos pos = entry.getKey();
            TargetType type = entry.getValue();
            double dx = (double)pos.getX() + 0.5 - this.mc.player.getX();
            if (dx * dx + (dz = (double)pos.getZ() + 0.5 - this.mc.player.getZ()) * dz > rangeSq || !this.mc.world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4) || type != TargetType.CHEST_MINECART && type != TargetType.MISROTATED_CHEST_MINECART && type != TargetType.DISPLACED_CHEST_MINECART && !this.validateBlockType(currentBlock = this.mc.world.getBlockState(pos).getBlock(), type)) continue;
            ++count;
        }
        return count;
    }

    public int getBrokenChestsCount() {
        return this.brokenChestsCount;
    }

    public int getLootFoundCount() {
        return this.lootFoundCount;
    }

    public Map<TargetType, Integer> getTargetCounts() {
        EnumMap<TargetType, Integer> counts = new EnumMap<TargetType, Integer>(TargetType.class);
        for (TargetType type : TargetType.values()) {
            counts.put(type, 0);
        }
        if (this.mc.player == null || this.mc.world == null) {
            return counts;
        }
        double rangeSq = Math.pow((double)((Integer)this.range.get()).intValue() * 16.0, 2.0);
        for (Map.Entry<BlockPos, TargetType> entry : this.targets.entrySet()) {
            Block currentBlock;
            double dz;
            BlockPos pos = entry.getKey();
            TargetType type = entry.getValue();
            double dx = (double)pos.getX() + 0.5 - this.mc.player.getX();
            if (dx * dx + (dz = (double)pos.getZ() + 0.5 - this.mc.player.getZ()) * dz > rangeSq || !this.mc.world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4) || type != TargetType.CHEST_MINECART && type != TargetType.MISROTATED_CHEST_MINECART && type != TargetType.DISPLACED_CHEST_MINECART && !this.validateBlockType(currentBlock = this.mc.world.getBlockState(pos).getBlock(), type)) continue;
            counts.put(type, (Integer)counts.get((Object)type) + 1);
        }
        return counts;
    }

    public static enum RenderMode {
        GLOW,
        SPECTRAL,
        PULSE;

    }

    public static enum BeamStyle {
        BOX,
        GUARDIAN;

    }

    public static enum ChestBeamMode {
        NONE,
        NEAREST,
        ALL;

    }

    public static enum SpawnerBeamMode {
        NONE,
        ALL;

    }

    public static enum TargetType {
        SPAWNER,
        CHEST,
        CHEST_MINECART,
        MISROTATED_CHEST_MINECART,
        DISPLACED_CHEST_MINECART,
        CUSTOM_BLOCK,
        MISROTATED_DEEPSLATE,
        LOW_Y_STONE_DIRT;

    }

    private record BeamData(Box box, SettingColor color) {
    }
}

