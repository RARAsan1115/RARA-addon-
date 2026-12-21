/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.longs.Long2ObjectMap
 *  it.unimi.dsi.fastutil.longs.Long2ObjectMaps
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.longs.LongOpenHashSet
 *  it.unimi.dsi.fastutil.longs.LongSet
 *  it.unimi.dsi.fastutil.longs.LongSets
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Receive
 *  meteordevelopment.meteorclient.events.render.Render3DEvent
 *  meteordevelopment.meteorclient.events.world.BlockUpdateEvent
 *  meteordevelopment.meteorclient.events.world.ChunkDataEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.renderer.ShapeMode
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.ColorSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.KeybindSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  meteordevelopment.meteorclient.utils.misc.Keybind
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.block.BlockState
 *  net.minecraft.block.Blocks
 *  net.minecraft.client.render.Camera
 *  net.minecraft.entity.Entity
 *  net.minecraft.fluid.FluidState
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket
 *  net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket
 *  net.minecraft.registry.RegistryKey
 *  net.minecraft.registry.tag.FluidTags
 *  net.minecraft.sound.SoundCategory
 *  net.minecraft.sound.SoundEvent
 *  net.minecraft.sound.SoundEvents
 *  net.minecraft.state.property.Properties
 *  net.minecraft.state.property.Property
 *  net.minecraft.text.Text
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.ChunkPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Direction$Axis
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.world.BlockView
 *  net.minecraft.world.World
 *  net.minecraft.world.chunk.Chunk
 *  net.minecraft.world.chunk.ChunkSection
 *  net.minecraft.world.chunk.WorldChunk
 */
package com.griefkit.modules;

import com.griefkit.GriefKit;
import com.griefkit.utils.MinecraftCompatCamera;
import com.griefkit.utils.XaeroMinimapWaypoints;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.BlockUpdateEvent;
import meteordevelopment.meteorclient.events.world.ChunkDataEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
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
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.FluidState;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class PortalSkipFinder
extends Module {
    private static final int PORTAL_SEARCH_RETRY_TICKS = 20;
    private static final int WAYPOINT_LOST_GRACE_TICKS = 200;
    private static final int MAX_ALTERNATIVE_PORTAL_PREVIEWS = 4;
    private static final long LAVA_SETTLE_QUIET_NANOS = 3000000000L;
    private static final int MAX_PENDING_CHUNK_SCANS_PER_TICK = 4;
    private static final long CHUNK_SCAN_BUDGET_NANOS = 2500000L;
    private static final int MAX_BFS_LAVA_BLOCKS = 256;
    private static boolean reflectionInitialized = false;
    private static Method getModuleMethod;
    private static Object modPaletteNewChunks;
    private static Object modLiquidNewChunks;
    private static Object modOldChunks;
    private static Object modPortalSkipDetection;
    private static Method methodIsEnabled;
    private static Method methodSetEnabled;
    private static Method methodPaletteIsNewChunk;
    private static Method methodLiquidIsNewChunk;
    private static Method methodIsOldChunk;
    private static Method methodIsOldChunkInverse;
    private static Method methodSetPortalRadius;
    private static Method methodSetSearchDelayTicks;
    private static Method methodGetHighlightsState;
    private static Method methodGetHighlightsSnapshot;
    private static Object settingLiquidOnlyAboveY0;
    private static Method methodSettingSetValue;
    private final SettingGroup sgGeneral;
    private final SettingGroup sgEra;
    private final SettingGroup sgPortalSkip;
    private final SettingGroup sgAlerts;
    private final SettingGroup sgLava;
    private final SettingGroup sgColors;
    private final SettingGroup sgRender;
    private final Setting<Boolean> syncWithXaeroPlus;
    private final Setting<Boolean> nativeXaeroMapCoexistence;
    private final Setting<Keybind> dismissNearestKey;
    private final Setting<TrackingFocus> trackingFocus;
    private final Setting<Boolean> classify112Blocks;
    private final Setting<Boolean> useXaeroPaletteNewChunks;
    private final Setting<Boolean> portalSkipEnabled;
    private final Setting<Integer> portalRadius;
    private final Setting<Integer> minPortalSpacing;
    private final Setting<Integer> portalHoldTicks;
    private final Setting<Boolean> showPortalBeam;
    private final Setting<Double> portalBeamRadius;
    private final Setting<Integer> portalBeamStrands;
    private final Setting<Boolean> alertsEnabled;
    private final Setting<AlertSound> alertSound;
    private final Setting<Double> soundVolume;
    private final Setting<Double> soundPitch;
    private final Setting<Boolean> xaeroWaypointPing;
    private final Setting<Integer> proximityDistance;
    private final Setting<Boolean> detectLiquidNewChunks;
    private final Setting<Boolean> onlyAboveY0;
    private final Setting<Boolean> lavaMarkerEnabled;
    private final Setting<Integer> verticalRadius;
    private final Setting<Integer> minFallHeight;
    private final Setting<SettingColor> color112;
    private final Setting<SettingColor> color119;
    private final Setting<SettingColor> newChunkColor;
    private final Setting<SettingColor> mixed112On119Color;
    private final Setting<Boolean> render3D;
    private final Setting<RenderMode> renderMode;
    private final Setting<Integer> glowLayers;
    private final Setting<Double> glowSpread;
    private final Setting<Integer> spectralFillAlpha;
    private final Setting<Integer> pulseMinAlpha;
    private final Setting<Integer> pulseMaxAlpha;
    private final LongSet oldChunks112;
    private final LongSet paletteNewChunks119;
    private final LongSet liquidNewChunks;
    private final Long2ObjectMap<TrailEra> chunkEraCache;
    private final Map<Long, PortalPreview> portalPreviews;
    private final Map<Long, TimedPortalPreview> alternativePortalPreviews;
    private final Set<Long> completedPortalSkips;
    private final Set<Long> proximityAlertedPreviews;
    private final Map<ChunkPos, Set<BlockPos>> portalBlocksByChunk;
    private final Map<Long, Long> lastFlowingLavaUpdateNanos;
    private final Queue<WorldChunk> pendingChunkScans;
    private final Set<Long> queuedChunkScanKeys;
    private Long activePortalSkipKey;
    private int portalSkipIdleTicksRemaining;
    private int portalSkipSearchRetryTicksRemaining;
    private int activePreviewValidationTicksRemaining;
    private int alternativePreviewValidationTicksRemaining;
    private int netherReentryTicksRemaining;
    private double compensatedTickBudget;
    private final Map<ChunkPos, List<Box>> lavaColumnBoxesByChunk;
    private final Set<ChunkPos> scannedLavaChunks;
    private final Set<ChunkPos> dirtyLavaChunks;
    private final Map<Long, PreviewWaypoint> previewWaypoints;
    private boolean waypointUnavailableNotified;
    private String lastDimension;
    private boolean xaeroPlusSyncedToNether;

    public PortalSkipFinder() {
        super(Categories.World, "portal-skip-finder", "Optimized trail investigator with re-entry portal exemption.");
        this.sgGeneral = this.settings.getDefaultGroup();
        this.sgEra = this.settings.createGroup("Era Classification & Tracking Focus");
        this.sgPortalSkip = this.settings.createGroup("Portal Skips");
        this.sgAlerts = this.settings.createGroup("Alerts & Notifications");
        this.sgLava = this.settings.createGroup("Lava Marker & Flow");
        this.sgColors = this.settings.createGroup("Colors");
        this.sgRender = this.settings.createGroup("3D Render & Styles");
        this.syncWithXaeroPlus = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("sync-xaeroplus")).defaultValue(true)).onChanged(v -> {
            if (this.isActive()) {
                this.syncToXaeroPlus(v != false && this.isNether());
            }
        })).build());
        this.nativeXaeroMapCoexistence = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("xaero-map-coexistence")).description("Lets XaeroPlus natively render chunk trails and portal skips on the Minimap and World Map without Skipper painting over them.")).defaultValue(true)).build());
        this.dismissNearestKey = this.sgGeneral.add((Setting)((KeybindSetting.Builder)((KeybindSetting.Builder)((KeybindSetting.Builder)new KeybindSetting.Builder().name("dismiss-nearest-key")).description("Dismisses the closest active portal preview.")).defaultValue(Keybind.none())).build());
        this.trackingFocus = this.sgEra.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("tracking-focus")).description("Adapts trail, portal, and lava filters for 1.12, 1.19+, mixed, or all trails.")).defaultValue(TrackingFocus.ALL)).build());
        this.classify112Blocks = this.sgEra.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("classify-1.12-old-chunks")).defaultValue(true)).onChanged(v -> {
            if (this.isActive() && ((Boolean)this.syncWithXaeroPlus.get()).booleanValue()) {
                this.syncToXaeroPlus(this.isNether());
            }
        })).build());
        this.useXaeroPaletteNewChunks = this.sgEra.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("use-palette-new-chunks")).defaultValue(true)).onChanged(v -> {
            if (this.isActive() && ((Boolean)this.syncWithXaeroPlus.get()).booleanValue()) {
                this.syncToXaeroPlus(this.isNether());
            }
        })).build());
        this.portalSkipEnabled = this.sgPortalSkip.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("enable-portal-skip")).defaultValue(true)).onChanged(v -> {
            if (this.isActive()) {
                this.syncPortalSkipDetection(v != false && this.isNether());
            }
        })).build());
        this.portalRadius = this.sgPortalSkip.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("portal-radius")).defaultValue(7)).min(3).sliderMax(32).onChanged(v -> {
            if (this.isActive() && ((Boolean)this.portalSkipEnabled.get()).booleanValue()) {
                this.syncPortalSkipDetection(this.isNether());
            }
        })).build());
        this.minPortalSpacing = this.sgPortalSkip.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-portal-spacing-blocks")).defaultValue(32)).min(16).sliderMax(128).build());
        this.portalHoldTicks = this.sgPortalSkip.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("portal-hold-ticks")).description("Combined idle and alternative hold ticks for portal skips.")).defaultValue(300)).min(0).sliderMax(25000).build());
        this.showPortalBeam = this.sgPortalSkip.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("show-portal-beam")).defaultValue(true)).build());
        this.portalBeamRadius = this.sgPortalSkip.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("portal-beam-radius")).defaultValue(0.12).min(0.02).sliderMax(0.5).visible(() -> this.showPortalBeam.get())).build());
        this.portalBeamStrands = this.sgPortalSkip.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("portal-beam-strands")).defaultValue(4)).min(1).sliderMax(12).visible(() -> this.showPortalBeam.get())).build());
        this.alertsEnabled = this.sgAlerts.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("Alerts")).description("Enables sound and proximity chat notifications when a portal skip is locked.")).defaultValue(true)).build());
        this.alertSound = this.sgAlerts.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("alert-sound")).defaultValue(AlertSound.ExperienceOrb)).visible(() -> this.alertsEnabled.get())).build());
        this.soundVolume = this.sgAlerts.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("sound-volume")).defaultValue(0.8).min(0.1).sliderMax(10.0).visible(() -> this.alertsEnabled.get())).build());
        this.soundPitch = this.sgAlerts.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("sound-pitch")).defaultValue(1.2).min(0.5).sliderMax(2.0).visible(() -> this.alertsEnabled.get())).build());
        this.xaeroWaypointPing = this.sgAlerts.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("xaero-waypoint-ping")).description("Drops a temporary Xaero's Minimap waypoint on the suggested portal skip when it is locked, and removes it once the suggestion is completed, dismissed or lost.")).defaultValue(true)).onChanged(this::onWaypointPingChanged)).build());
        this.proximityDistance = this.sgAlerts.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("proximity-distance")).description("Distance in blocks to trigger the proximity chat alert.")).defaultValue(64)).min(16).sliderMax(256).visible(() -> this.alertsEnabled.get())).build());
        this.detectLiquidNewChunks = this.sgLava.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("liquid-new-chunks")).defaultValue(true)).onChanged(v -> {
            if (this.isActive() && ((Boolean)this.syncWithXaeroPlus.get()).booleanValue()) {
                this.syncToXaeroPlus(this.isNether());
            }
        })).build());
        this.onlyAboveY0 = this.sgLava.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("only-above-y0")).defaultValue(true)).onChanged(v -> {
            if (this.isActive() && ((Boolean)this.syncWithXaeroPlus.get()).booleanValue()) {
                this.syncToXaeroPlus(this.isNether());
            }
        })).build());
        this.lavaMarkerEnabled = this.sgLava.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("enable-lava-marker")).defaultValue(true)).build());
        this.verticalRadius = this.sgLava.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("vertical-radius")).defaultValue(64)).min(0).sliderMax(128).build());
        this.minFallHeight = this.sgLava.add((Setting)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("min-fall-height")).defaultValue(5)).min(0).sliderMax(32).build());
        this.color112 = this.sgColors.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("1.12-color")).description("Unified color for 1.12 old chunks, old portals, and old lava markers.")).defaultValue(new SettingColor(255, 185, 0, 150)).build());
        this.color119 = this.sgColors.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("1.19-color")).description("Unified color for 1.19+ trails, portal skips, and trail lava markers.")).defaultValue(new SettingColor(0, 215, 255, 190)).build());
        this.newChunkColor = this.sgColors.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("new-chunk-color")).description("Color for fresh/new chunks and their respective lava indicators.")).defaultValue(new SettingColor(255, 60, 60, 75)).build());
        this.mixed112On119Color = this.sgColors.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("mixed-1.12-traversed-color")).description("Dedicated color for mixed 1.12 traversed trail states.")).defaultValue(new SettingColor(255, 100, 255, 150)).build());
        this.render3D = this.sgRender.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("render-3d-boxes")).defaultValue(true)).build());
        this.renderMode = this.sgRender.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("lava-render-mode")).defaultValue(RenderMode.GLOW)).build());
        this.glowLayers = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("glow-layers")).defaultValue(3)).min(1).sliderMax(6).visible(() -> this.renderMode.get() != RenderMode.SPECTRAL)).build());
        this.glowSpread = this.sgRender.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("glow-spread")).defaultValue(0.04).min(0.01).sliderMax(0.15).visible(() -> this.renderMode.get() != RenderMode.SPECTRAL)).build());
        this.spectralFillAlpha = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("spectral-fill-alpha")).defaultValue(40)).min(0).max(200).visible(() -> this.renderMode.get() == RenderMode.SPECTRAL)).build());
        this.pulseMinAlpha = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("pulse-min-alpha")).description("Lowest opacity reached during the pulse effect.")).defaultValue(15)).min(0).max(255).sliderMax(100).visible(() -> this.renderMode.get() == RenderMode.PULSE)).build());
        this.pulseMaxAlpha = this.sgRender.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("pulse-max-alpha")).description("Highest opacity reached during the pulse effect.")).defaultValue(220)).min(0).max(255).sliderMax(255).visible(() -> this.renderMode.get() == RenderMode.PULSE)).build());
        this.oldChunks112 = LongSets.synchronize((LongSet)new LongOpenHashSet());
        this.paletteNewChunks119 = LongSets.synchronize((LongSet)new LongOpenHashSet());
        this.liquidNewChunks = LongSets.synchronize((LongSet)new LongOpenHashSet());
        this.chunkEraCache = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap<>());
        this.portalPreviews = new ConcurrentHashMap<Long, PortalPreview>();
        this.alternativePortalPreviews = new ConcurrentHashMap<Long, TimedPortalPreview>();
        this.completedPortalSkips = ConcurrentHashMap.newKeySet();
        this.proximityAlertedPreviews = ConcurrentHashMap.newKeySet();
        this.portalBlocksByChunk = new ConcurrentHashMap<ChunkPos, Set<BlockPos>>();
        this.lastFlowingLavaUpdateNanos = new ConcurrentHashMap<Long, Long>();
        this.pendingChunkScans = new ConcurrentLinkedQueue<WorldChunk>();
        this.queuedChunkScanKeys = ConcurrentHashMap.newKeySet();
        this.netherReentryTicksRemaining = 0;
        this.lavaColumnBoxesByChunk = new ConcurrentHashMap<ChunkPos, List<Box>>();
        this.scannedLavaChunks = ConcurrentHashMap.newKeySet();
        this.dirtyLavaChunks = ConcurrentHashMap.newKeySet();
        this.previewWaypoints = new HashMap<Long, PreviewWaypoint>();
        this.lastDimension = "";
    }

    public void onActivate() {
        PortalSkipFinder.initReflection();
        this.clearData();
        this.lastDimension = this.mc.world == null ? "" : this.mc.world.getRegistryKey().getValue().toString();
        boolean inNether = this.isNether();
        if (inNether) {
            this.netherReentryTicksRemaining = 60;
            this.portalSkipIdleTicksRemaining = (Integer)this.portalHoldTicks.get();
            this.refreshLoadedChunks();
        }
        if (((Boolean)this.syncWithXaeroPlus.get()).booleanValue()) {
            this.syncToXaeroPlus(inNether);
        }
        this.syncPortalSkipDetection((Boolean)this.portalSkipEnabled.get() != false && inNether);
    }

    public void onDeactivate() {
        this.clearData();
        this.lastDimension = "";
        if (((Boolean)this.syncWithXaeroPlus.get()).booleanValue()) {
            this.syncToXaeroPlus(false);
        }
    }

    private void onWaypointPingChanged(boolean enabled) {
        this.waypointUnavailableNotified = false;
        if (!enabled) {
            this.clearPreviewWaypoints();
        }
    }

    private void clearPreviewWaypoints() {
        this.previewWaypoints.values().forEach(waypoint -> XaeroMinimapWaypoints.remove(waypoint.handle()));
        this.previewWaypoints.clear();
    }

    private void syncPreviewWaypoints(int elapsedTicks) {
        boolean enabled = (Boolean)this.xaeroWaypointPing.get() != false && this.isNether();
        this.previewWaypoints.entrySet().removeIf(entry -> {
            boolean keep;
            PreviewWaypoint waypoint = (PreviewWaypoint)entry.getValue();
            if (enabled && this.portalPreviews.containsKey(entry.getKey())) {
                waypoint.missingTicks = 0;
                return false;
            }
            boolean bl = keep = enabled && !this.completedPortalSkips.contains(entry.getKey()) && this.portalPreviews.isEmpty() && (waypoint.missingTicks += elapsedTicks) <= 200;
            if (keep) {
                return false;
            }
            XaeroMinimapWaypoints.remove(waypoint.handle());
            return true;
        });
        if (!enabled) {
            return;
        }
        for (Map.Entry<Long, PortalPreview> entry2 : this.portalPreviews.entrySet()) {
            if (this.previewWaypoints.containsKey(entry2.getKey())) continue;
            PortalSite site = entry2.getValue().site();
            BlockPos marker = site.axis() == Direction.Axis.X ? site.base().add(1, 1, 0) : site.base().add(0, 1, 1);
            XaeroMinimapWaypoints.Handle handle = XaeroMinimapWaypoints.addTemporary(marker.getX(), marker.getY(), marker.getZ(), "Portal Skip", "P", "PURPLE");
            if (handle != null) {
                this.previewWaypoints.put(entry2.getKey(), new PreviewWaypoint(handle));
                continue;
            }
            if (XaeroMinimapWaypoints.isAvailable() || this.waypointUnavailableNotified) continue;
            this.waypointUnavailableNotified = true;
            try {
                this.mc.inGameHud.getChatHud().addMessage((Text)Text.literal((String)"\u00a76[Skipper] \u00a7cXaero's Minimap was not found, so the portal waypoint ping is unavailable."));
            }
            catch (Exception exception) {}
        }
    }

    private void clearData() {
        this.clearPreviewWaypoints();
        this.oldChunks112.clear();
        this.paletteNewChunks119.clear();
        this.liquidNewChunks.clear();
        this.chunkEraCache.clear();
        this.portalPreviews.clear();
        this.alternativePortalPreviews.clear();
        this.completedPortalSkips.clear();
        this.proximityAlertedPreviews.clear();
        this.portalBlocksByChunk.clear();
        this.lastFlowingLavaUpdateNanos.clear();
        this.pendingChunkScans.clear();
        this.queuedChunkScanKeys.clear();
        this.activePortalSkipKey = null;
        this.portalSkipIdleTicksRemaining = 0;
        this.portalSkipSearchRetryTicksRemaining = 0;
        this.activePreviewValidationTicksRemaining = 0;
        this.alternativePreviewValidationTicksRemaining = 0;
        this.netherReentryTicksRemaining = 0;
        this.compensatedTickBudget = 0.0;
        this.lavaColumnBoxesByChunk.clear();
        this.scannedLavaChunks.clear();
        this.dirtyLavaChunks.clear();
    }

    private int consumeCompensatedTicks() {
        // Timethrottle is not part of this addon; treat every tick as one game tick.
        return 1;
    }

    public boolean isNativeXaeroMapCoexistence() {
        return (Boolean)this.nativeXaeroMapCoexistence.get();
    }

    private boolean isNether() {
        return this.mc.world != null && this.mc.world.getRegistryKey().equals(World.NETHER);
    }

    private static double squaredDistanceTo(BlockPos pos, double x, double y, double z) {
        double dx = (double)pos.getX() + 0.5 - x;
        double dy = (double)pos.getY() + 0.5 - y;
        double dz = (double)pos.getZ() + 0.5 - z;
        return dx * dx + dy * dy + dz * dz;
    }

    private static double squaredDistanceBetween(BlockPos a, BlockPos b) {
        double dx = a.getX() - b.getX();
        double dy = a.getY() - b.getY();
        double dz = a.getZ() - b.getZ();
        return dx * dx + dy * dy + dz * dz;
    }

    private static int getChunkChebyshevDistance(ChunkPos a, ChunkPos b) {
        return Math.max(Math.abs(a.x - b.x), Math.abs(a.z - b.z));
    }

    private void updateDimension() {
        if (this.mc.world == null) {
            return;
        }
        String dimension = this.mc.world.getRegistryKey().getValue().toString();
        if (!dimension.equals(this.lastDimension)) {
            this.clearData();
            this.lastDimension = dimension;
            boolean inNether = this.mc.world.getRegistryKey().equals(World.NETHER);
            if (inNether) {
                this.netherReentryTicksRemaining = 60;
                this.portalSkipIdleTicksRemaining = (Integer)this.portalHoldTicks.get();
                this.refreshLoadedChunks();
            }
            if (((Boolean)this.syncWithXaeroPlus.get()).booleanValue()) {
                this.syncToXaeroPlus(inNether);
            }
            this.syncPortalSkipDetection((Boolean)this.portalSkipEnabled.get() != false && inNether);
        }
    }

    private void refreshLoadedChunks() {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        ChunkPos playerChunk = this.mc.player.getChunkPos();
        int scanRadius = (Integer)this.mc.options.getViewDistance().getValue() + (Integer)this.portalRadius.get() + 2;
        for (int chunkX = playerChunk.x - scanRadius; chunkX <= playerChunk.x + scanRadius; ++chunkX) {
            for (int chunkZ = playerChunk.z - scanRadius; chunkZ <= playerChunk.z + scanRadius; ++chunkZ) {
                if (!this.mc.world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) continue;
                this.queueChunkScan(this.mc.world.getChunk(chunkX, chunkZ));
            }
        }
    }

    private boolean queueChunkScan(WorldChunk chunk) {
        if (chunk == null || !this.queuedChunkScanKeys.add(chunk.getPos().toLong())) {
            return false;
        }
        this.pendingChunkScans.add(chunk);
        return true;
    }

    private void processPendingChunkScans() {
        WorldChunk chunk;
        long startNanos = System.nanoTime();
        for (int processed = 0; processed < 4 && (processed == 0 || System.nanoTime() - startNanos < 2500000L) && (chunk = this.pendingChunkScans.poll()) != null; ++processed) {
            this.queuedChunkScanKeys.remove(chunk.getPos().toLong());
            if (!this.mc.world.getChunkManager().isChunkLoaded(chunk.getPos().x, chunk.getPos().z)) continue;
            this.processChunkInstant(chunk);
        }
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (this.mc.world == null) {
            return;
        }
        this.updateDimension();
        if (!this.isNether()) {
            return;
        }
        Packet packet = event.packet;
        if (packet instanceof BlockUpdateS2CPacket) {
            BlockUpdateS2CPacket packet2 = (BlockUpdateS2CPacket)packet;
            this.handleSingleBlockUpdate(packet2.getPos(), packet2.getState());
        } else {
            packet = event.packet;
            if (packet instanceof ChunkDeltaUpdateS2CPacket) {
                ChunkDeltaUpdateS2CPacket packet3 = (ChunkDeltaUpdateS2CPacket)packet;
                packet3.visitUpdates(this::handleSingleBlockUpdate);
            }
        }
    }

    private void handleSingleBlockUpdate(BlockPos pos, BlockState state) {
        if (this.netherReentryTicksRemaining <= 0) {
            this.updatePortalBlockIndex(pos, state);
            if (((Boolean)this.portalSkipEnabled.get()).booleanValue() && state.isOf(Blocks.NETHER_PORTAL)) {
                this.markPortalSkipCompleted(pos);
            }
        }
        this.recordFlowingLavaUpdate(pos, state);
        if (!((Boolean)this.lavaMarkerEnabled.get()).booleanValue()) {
            return;
        }
        if (state.isOf(Blocks.LAVA) || state.isAir()) {
            ChunkPos cp = new ChunkPos(pos);
            this.scannedLavaChunks.remove(cp);
            this.dirtyLavaChunks.add(cp);
        }
    }

    @EventHandler
    private void onBlockUpdate(BlockUpdateEvent event) {
        if (this.mc.world == null) {
            return;
        }
        this.updateDimension();
        if (!this.isNether()) {
            return;
        }
        if (this.netherReentryTicksRemaining <= 0) {
            this.updatePortalBlockIndex(event.pos, event.newState);
            if (((Boolean)this.portalSkipEnabled.get()).booleanValue() && event.newState.isOf(Blocks.NETHER_PORTAL)) {
                this.markPortalSkipCompleted(event.pos);
            }
        }
        this.recordFlowingLavaUpdate(event.pos, event.newState);
        if (!((Boolean)this.lavaMarkerEnabled.get()).booleanValue()) {
            return;
        }
        BlockState ns = event.newState;
        if (ns.isOf(Blocks.LAVA) || ns.isAir()) {
            ChunkPos cp = new ChunkPos(event.pos);
            this.scannedLavaChunks.remove(cp);
            this.dirtyLavaChunks.add(cp);
        }
    }

    @EventHandler
    private void onChunkData(ChunkDataEvent event) {
        if (this.mc.world == null) {
            return;
        }
        this.updateDimension();
        if (!this.isNether()) {
            return;
        }
        this.queueChunkScan(event.chunk());
    }

    private void processChunkInstant(WorldChunk chunk) {
        if (chunk == null) {
            return;
        }
        this.classifyChunkEra(chunk);
        this.scanPortalBlocks(chunk);
        if (((Boolean)this.lavaMarkerEnabled.get()).booleanValue()) {
            this.scanLavaChunk((Chunk)chunk);
            this.scannedLavaChunks.add(chunk.getPos());
        }
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        int elapsedTicks = this.consumeCompensatedTicks();
        this.updateDimension();
        this.syncPreviewWaypoints(elapsedTicks);
        if (!this.isNether()) {
            return;
        }
        if (this.mc.currentScreen == null && ((Keybind)this.dismissNearestKey.get()).isPressed()) {
            this.dismissNearestPortalPreview();
        }
        this.processPendingChunkScans();
        if (this.netherReentryTicksRemaining > 0) {
            this.netherReentryTicksRemaining = Math.max(0, this.netherReentryTicksRemaining - elapsedTicks);
            return;
        }
        this.tickAlternativePortalPreviews(elapsedTicks);
        this.detectCompletedPortalPreview();
        if (this.activePreviewValidationTicksRemaining > 0) {
            this.activePreviewValidationTicksRemaining = Math.max(0, this.activePreviewValidationTicksRemaining - elapsedTicks);
        } else if (!this.portalPreviews.isEmpty()) {
            this.activePreviewValidationTicksRemaining = 10;
            this.validateActivePortalPreview();
        }
        if (((Boolean)this.alertsEnabled.get()).booleanValue() && this.mc.player != null) {
            double thresholdSq = (double)((Integer)this.proximityDistance.get()).intValue() * (double)((Integer)this.proximityDistance.get()).intValue();
            BlockPos playerBlockPos = this.mc.player.getBlockPos();
            for (Map.Entry<Long, PortalPreview> entry : this.portalPreviews.entrySet()) {
                BlockPos base;
                double distSq;
                long key = entry.getKey();
                if (this.proximityAlertedPreviews.contains(key) || !((distSq = PortalSkipFinder.squaredDistanceBetween(playerBlockPos, base = entry.getValue().site().base())) <= thresholdSq)) continue;
                this.proximityAlertedPreviews.add(key);
                int blocksAway = (int)Math.sqrt(distSq);
                try {
                    this.mc.inGameHud.getChatHud().addMessage((Text)Text.literal((String)("\u00a76[Skipper] \u00a7ePotential portal skip detected approximately \u00a7b" + blocksAway + " blocks away\u00a7e!")));
                }
                catch (Exception exception) {}
            }
            this.proximityAlertedPreviews.retainAll(this.portalPreviews.keySet());
        }
        if (((Boolean)this.lavaMarkerEnabled.get()).booleanValue() && !this.dirtyLavaChunks.isEmpty()) {
            ChunkPos cp = this.dirtyLavaChunks.iterator().next();
            this.dirtyLavaChunks.remove(cp);
            this.scannedLavaChunks.remove(cp);
            if (this.mc.world.getChunkManager().isChunkLoaded(cp.x, cp.z)) {
                WorldChunk chunk = this.mc.world.getChunk(cp.x, cp.z);
                this.classifyChunkEra(chunk);
                this.scanLavaChunk((Chunk)chunk);
                this.scannedLavaChunks.add(cp);
            }
        }
        if (!((Boolean)this.portalSkipEnabled.get()).booleanValue()) {
            this.portalPreviews.clear();
            this.alternativePortalPreviews.clear();
            this.activePortalSkipKey = null;
            this.activePreviewValidationTicksRemaining = 0;
            this.alternativePreviewValidationTicksRemaining = 0;
            return;
        }
        if (this.portalSkipIdleTicksRemaining > 0) {
            this.portalSkipIdleTicksRemaining = Math.max(0, this.portalSkipIdleTicksRemaining - elapsedTicks);
            return;
        }
        if (this.portalSkipSearchRetryTicksRemaining > 0) {
            this.portalSkipSearchRetryTicksRemaining = Math.max(0, this.portalSkipSearchRetryTicksRemaining - elapsedTicks);
            return;
        }
        this.scanPortalSkipCandidates();
        this.portalSkipSearchRetryTicksRemaining = 20;
    }

    private void dismissNearestPortalPreview() {
        double distSq;
        if (this.portalPreviews.isEmpty() && this.alternativePortalPreviews.isEmpty()) {
            return;
        }
        long nearestKey = -1L;
        double minDistanceSq = Double.MAX_VALUE;
        double px = this.mc.player.getX();
        double py = this.mc.player.getY();
        double pz = this.mc.player.getZ();
        for (Map.Entry<Long, PortalPreview> entry : this.portalPreviews.entrySet()) {
            distSq = PortalSkipFinder.squaredDistanceTo(entry.getValue().site().base(), px, py, pz);
            if (!(distSq < minDistanceSq)) continue;
            minDistanceSq = distSq;
            nearestKey = entry.getKey();
        }
        for (Map.Entry<Long, TimedPortalPreview> entry : this.alternativePortalPreviews.entrySet()) {
            distSq = PortalSkipFinder.squaredDistanceTo((entry.getValue()).preview().site().base(), px, py, pz);
            if (!(distSq < minDistanceSq)) continue;
            minDistanceSq = distSq;
            nearestKey = entry.getKey();
        }
        if (nearestKey != -1L) {
            this.completePortalPreview(nearestKey, this.portalPreviews.containsKey(nearestKey));
            try {
                this.mc.inGameHud.getChatHud().addMessage((Text)Text.literal((String)"\u00a76[Skipper] \u00a7eNearest portal preview dismissed manually."));
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    }

    private void tickAlternativePortalPreviews(int elapsedTicks) {
        if (this.alternativePortalPreviews.isEmpty()) {
            return;
        }
        this.alternativePortalPreviews.replaceAll((key, timed) -> new TimedPortalPreview(timed.preview(), timed.ticksRemaining() - elapsedTicks));
        this.alternativePortalPreviews.entrySet().removeIf(entry -> (entry.getValue()).ticksRemaining() <= 0);
        if (this.alternativePortalPreviews.isEmpty()) {
            return;
        }
        if (this.alternativePreviewValidationTicksRemaining > 0) {
            this.alternativePreviewValidationTicksRemaining = Math.max(0, this.alternativePreviewValidationTicksRemaining - elapsedTicks);
            return;
        }
        this.alternativePreviewValidationTicksRemaining = 10;
        this.alternativePortalPreviews.entrySet().removeIf(entry -> this.isPortalPreviewUnsafe((Long)entry.getKey(), (entry.getValue()).preview()));
    }

    private boolean isPortalPreviewUnsafe(long previewKey, PortalPreview preview) {
        int startOffset;
        int centerX = ChunkPos.getPackedX((long)previewKey);
        int centerZ = ChunkPos.getPackedZ((long)previewKey);
        int width = (Integer)this.portalRadius.get();
        long now = System.nanoTime();
        for (int xOffset = startOffset = -(width / 2); xOffset < startOffset + width; ++xOffset) {
            for (int zOffset = startOffset; zOffset < startOffset + width; ++zOffset) {
                if (!this.hasTrailChunkFlowOrUnloaded(centerX + xOffset, centerZ + zOffset, now)) continue;
                return true;
            }
        }
        if (this.findNearbyPortal(previewKey) != null) {
            return true;
        }
        if (!this.isPortalSiteLoaded(preview.site())) {
            return true;
        }
        return !this.isLavaSafePortalSite(preview.site().base(), preview.site().axis());
    }

    private boolean hasTrailChunkFlowOrUnloaded(int chunkX, int chunkZ, long now) {
        long chunkKey = ChunkPos.toLong((int)chunkX, (int)chunkZ);
        if (!this.mc.world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) {
            return true;
        }
        long lastFlowUpdate = this.lastFlowingLavaUpdateNanos.getOrDefault(chunkKey, 0L);
        if (lastFlowUpdate > 0L && now - lastFlowUpdate < 3000000000L) {
            return true;
        }
        WorldChunk chunk = this.mc.world.getChunk(chunkX, chunkZ);
        if (this.lavaColumnBoxesByChunk.containsKey(chunk.getPos())) {
            return true;
        }
        for (ChunkSection section : chunk.getSectionArray()) {
            if (section == null || section.isEmpty() || !section.hasAny(blockState -> {
                FluidState fluid = blockState.getFluidState();
                return fluid.isIn(FluidTags.LAVA) && !fluid.isStill();
            })) continue;
            return true;
        }
        return false;
    }

    private boolean isPortalSiteLoaded(PortalSite site) {
        BlockPos base = site.base();
        for (int horizontal = 0; horizontal < 4; ++horizontal) {
            int x = base.getX() + (site.axis() == Direction.Axis.X ? horizontal : 0);
            int z = base.getZ() + (site.axis() == Direction.Axis.Z ? horizontal : 0);
            if (this.mc.world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            return false;
        }
        return true;
    }

    private void recordFlowingLavaUpdate(BlockPos pos, BlockState state) {
        FluidState fluid = state.getFluidState();
        if (fluid.isIn(FluidTags.LAVA) && !fluid.isStill()) {
            long chunkKey = ChunkPos.toLong((int)(pos.getX() >> 4), (int)(pos.getZ() >> 4));
            this.lastFlowingLavaUpdateNanos.put(chunkKey, System.nanoTime());
            if (!this.portalPreviews.isEmpty()) {
                this.activePreviewValidationTicksRemaining = 0;
            }
        }
    }

    private static boolean isModernNetherBlock(BlockState state) {
        return state.isOf(Blocks.NETHER_GOLD_ORE) || state.isOf(Blocks.ANCIENT_DEBRIS) || state.isOf(Blocks.BLACKSTONE) || state.isOf(Blocks.BASALT) || state.isOf(Blocks.SOUL_SOIL) || state.isOf(Blocks.CRIMSON_NYLIUM) || state.isOf(Blocks.WARPED_NYLIUM) || state.isOf(Blocks.CRIMSON_STEM) || state.isOf(Blocks.WARPED_STEM) || state.isOf(Blocks.SHROOMLIGHT) || state.isOf(Blocks.CRYING_OBSIDIAN) || state.isOf(Blocks.GILDED_BLACKSTONE);
    }

    private void classifyChunkEra(WorldChunk chunk) {
        ChunkPos cpos = chunk.getPos();
        long key = cpos.toLong();
        ChunkSection[] sections = chunk.getSectionArray();
        boolean has116Blocks = false;
        boolean hasNetherTerrain = false;
        for (ChunkSection section : sections) {
            if (section == null || section.isEmpty()) continue;
            if (section.hasAny(PortalSkipFinder::isModernNetherBlock)) {
                has116Blocks = true;
                break;
            }
            if (!section.hasAny(s -> s.isOf(Blocks.NETHERRACK) || s.isOf(Blocks.NETHER_QUARTZ_ORE) || s.isOf(Blocks.SOUL_SAND))) continue;
            hasNetherTerrain = true;
        }
        boolean isXaeroPaletteNew = (Boolean)this.useXaeroPaletteNewChunks.get() != false && this.isXaeroPaletteNewChunk(cpos.x, cpos.z);
        boolean isXaeroOld = this.isXaeroOldChunk(cpos.x, cpos.z);
        boolean isXaeroLiquidNew = this.isXaeroLiquidNewChunk(cpos.x, cpos.z);
        if (isXaeroLiquidNew) {
            this.liquidNewChunks.add(key);
        }
        if (((Boolean)this.classify112Blocks.get()).booleanValue() && hasNetherTerrain && !has116Blocks || isXaeroOld) {
            this.oldChunks112.add(key);
            if (isXaeroPaletteNew || isXaeroLiquidNew) {
                this.paletteNewChunks119.add(key);
            } else {
                this.paletteNewChunks119.remove(key);
            }
        } else if (has116Blocks || isXaeroPaletteNew) {
            this.paletteNewChunks119.add(key);
            this.oldChunks112.remove(key);
        } else {
            this.oldChunks112.remove(key);
        }
        this.chunkEraCache.put(key, this.computeChunkEraInternal(key, isXaeroOld, isXaeroPaletteNew, isXaeroLiquidNew));
    }

    private TrailEra computeChunkEraInternal(long chunkKey, boolean isXaeroOld, boolean isXaeroPaletteNew, boolean isXaeroLiquidNew) {
        boolean isReloaded119;
        boolean is112 = this.oldChunks112.contains(chunkKey) || isXaeroOld;
        boolean bl = isReloaded119 = (Boolean)this.useXaeroPaletteNewChunks.get() != false && isXaeroPaletteNew || this.liquidNewChunks.contains(chunkKey) || isXaeroLiquidNew || this.paletteNewChunks119.contains(chunkKey);
        if (is112 && isReloaded119) {
            return TrailEra.ERA_MIXED_1_12_TRAIL;
        }
        if (is112) {
            return TrailEra.ERA_1_12;
        }
        if (isReloaded119) {
            return TrailEra.ERA_1_19_FRESH;
        }
        return TrailEra.ERA_1_19_TRAIL;
    }

    public TrailEra getChunkEra(long chunkKey) {
        TrailEra cached = this.chunkEraCache.get(chunkKey);
        if (cached != null) {
            return cached;
        }
        int cx = ChunkPos.getPackedX((long)chunkKey);
        int cz = ChunkPos.getPackedZ((long)chunkKey);
        TrailEra computed = this.computeChunkEraInternal(chunkKey, this.isXaeroOldChunk(cx, cz), (Boolean)this.useXaeroPaletteNewChunks.get() != false && this.isXaeroPaletteNewChunk(cx, cz), this.isXaeroLiquidNewChunk(cx, cz));
        this.chunkEraCache.put(chunkKey, computed);
        return computed;
    }

    public TrailEra trailEra(int chunkX, int chunkZ) {
        if (this.mc.world == null) {
            return null;
        }
        if (!this.isNether()) {
            return this.xaeroTrailEra(chunkX, chunkZ);
        }
        TrailEra era = this.getChunkEra(ChunkPos.toLong((int)chunkX, (int)chunkZ));
        return era != TrailEra.ERA_1_19_TRAIL ? era : null;
    }

    public TrailEra xaeroTrailEra(int chunkX, int chunkZ) {
        boolean fresh;
        if (this.mc.world == null) {
            return null;
        }
        boolean old = !this.mc.world.getRegistryKey().equals(World.END) && this.externalTrailSignal(modOldChunks, methodIsOldChunk, chunkX, chunkZ);
        boolean bl = fresh = (Boolean)this.useXaeroPaletteNewChunks.get() != false && this.externalTrailSignal(modPaletteNewChunks, methodPaletteIsNewChunk, chunkX, chunkZ);
        if (old && fresh) {
            return TrailEra.ERA_MIXED_1_12_TRAIL;
        }
        if (old) {
            return TrailEra.ERA_1_12;
        }
        return fresh ? TrailEra.ERA_1_19_FRESH : null;
    }

    public static TrailEra followerTrailEra(TrailEra era, boolean modern) {
        if (era == TrailEra.ERA_1_19_FRESH) {
            return null;
        }
        if (era != null) {
            return era;
        }
        return modern ? TrailEra.ERA_1_19_TRAIL : null;
    }

    public TrailEra xaeroFollowerTrailEra(int chunkX, int chunkZ) {
        TrailEra era = this.xaeroTrailEra(chunkX, chunkZ);
        boolean modern = era == null && this.externalTrailSignal(modOldChunks, methodIsOldChunkInverse, chunkX, chunkZ);
        return PortalSkipFinder.followerTrailEra(era, modern);
    }

    public boolean externalOldTrailsAvailable() {
        return methodIsOldChunk != null && PortalSkipFinder.isXaeroModuleEnabled(modOldChunks);
    }

    public boolean externalNewTrailsAvailable() {
        return (Boolean)this.useXaeroPaletteNewChunks.get() != false && methodPaletteIsNewChunk != null && PortalSkipFinder.isXaeroModuleEnabled(modPaletteNewChunks);
    }

    public boolean externalModernTrailsAvailable() {
        return this.externalOldTrailsAvailable() && methodIsOldChunkInverse != null;
    }

    private boolean externalTrailSignal(Object module, Method method, int chunkX, int chunkZ) {
        if (method == null || !PortalSkipFinder.isXaeroModuleEnabled(module)) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(method.invoke(module, chunkX, chunkZ, this.mc.world.getRegistryKey()));
        }
        catch (ReflectiveOperationException e) {
            throw new TrailDataException(e);
        }
    }

    public boolean shouldSkipEra(TrailEra era) {
        return switch (((TrackingFocus)((Object)this.trackingFocus.get())).ordinal()) {
            default -> throw new MatchException(null, null);
            case 1 -> {
                if (era != TrailEra.ERA_1_12 && era != TrailEra.ERA_MIXED_1_12_TRAIL) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (era != TrailEra.ERA_1_19_FRESH && era != TrailEra.ERA_1_19_TRAIL) {
                    yield true;
                }
                yield false;
            }
            case 3 -> {
                if (era != TrailEra.ERA_MIXED_1_12_TRAIL && era != TrailEra.ERA_1_12) {
                    yield true;
                }
                yield false;
            }
            case 0 -> false;
        };
    }

    private TrailEra detectClusterEra(long centerChunkKey) {
        int cx = ChunkPos.getPackedX((long)centerChunkKey);
        int cz = ChunkPos.getPackedZ((long)centerChunkKey);
        boolean seen112 = false;
        boolean seen119 = false;
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                TrailEra e = this.getChunkEra(ChunkPos.toLong((int)(cx + dx), (int)(cz + dz)));
                if (e == TrailEra.ERA_MIXED_1_12_TRAIL) {
                    return TrailEra.ERA_MIXED_1_12_TRAIL;
                }
                if (e == TrailEra.ERA_1_12) {
                    seen112 = true;
                }
                if (e != TrailEra.ERA_1_19_FRESH && e != TrailEra.ERA_1_19_TRAIL) continue;
                seen119 = true;
            }
        }
        if (seen112 && seen119) {
            return TrailEra.ERA_MIXED_1_12_TRAIL;
        }
        if (seen112) {
            return TrailEra.ERA_1_12;
        }
        return TrailEra.ERA_1_19_TRAIL;
    }

    private void scanPortalSkipCandidates() {
        Long primaryKey;
        long key;
        LongIterator longIterator;
        Object detector = this.getPortalSkipDetectionModule();
        if (detector == null || !PortalSkipFinder.isXaeroModuleEnabled(detector)) {
            this.portalPreviews.clear();
            this.alternativePortalPreviews.clear();
            this.activePortalSkipKey = null;
            return;
        }
        int playerChunkX = this.mc.player.getChunkPos().x;
        int playerChunkZ = this.mc.player.getChunkPos().z;
        int searchRange = Math.max(48, (Integer)this.mc.options.getViewDistance().getValue() + (Integer)this.portalRadius.get() + 16);
        LongOpenHashSet currentHighlights = new LongOpenHashSet();
        Iterable<?> highlights = this.getPortalSkipHighlights(detector);
        for (Object highlight : highlights) {
            if (!(highlight instanceof Number)) continue;
            Number number = (Number)highlight;
            key = number.longValue();
            int chunkX = ChunkPos.getPackedX((long)key);
            int chunkZ = ChunkPos.getPackedZ((long)key);
            if (Math.max(Math.abs(chunkX - playerChunkX), Math.abs(chunkZ - playerChunkZ)) > searchRange) continue;
            currentHighlights.add(key);
        }
        this.completedPortalSkips.removeIf(arg_0 -> PortalSkipFinder.lambda$scanPortalSkipCandidates$0((LongSet)currentHighlights, arg_0));
        if (this.activePortalSkipKey != null && this.portalPreviews.containsKey(this.activePortalSkipKey)) {
            return;
        }
        ArrayList<Long> candidates = new ArrayList<Long>();
        int requiredTrailWidth = (Integer)this.portalRadius.get();
        longIterator = currentHighlights.iterator();
        while (longIterator.hasNext()) {
            TrailEra clusterEra;
            int cz;
            int cx;
            key = longIterator.nextLong();
            if (this.completedPortalSkips.contains(key) || !this.hasFullPortalTrailWidth(cx = ChunkPos.getPackedX((long)key), cz = ChunkPos.getPackedZ((long)key), requiredTrailWidth, (LongSet)currentHighlights) || this.shouldSkipEra(clusterEra = this.detectClusterEra(key))) continue;
            candidates.add(key);
        }
        Vec3d lookVec = this.mc.player.getRotationVector();
        double px = this.mc.player.getX();
        double py = this.mc.player.getY();
        double pz = this.mc.player.getZ();
        candidates.sort((k1, k2) -> {
            BlockPos site1 = new BlockPos(ChunkPos.getPackedX((long)k1) * 16 + 8, (int)py, ChunkPos.getPackedZ((long)k1) * 16 + 8);
            BlockPos site2 = new BlockPos(ChunkPos.getPackedX((long)k2) * 16 + 8, (int)py, ChunkPos.getPackedZ((long)k2) * 16 + 8);
            Vec3d dir1 = new Vec3d((double)site1.getX() - px, 0.0, (double)site1.getZ() - pz).normalize();
            Vec3d dir2 = new Vec3d((double)site2.getX() - px, 0.0, (double)site2.getZ() - pz).normalize();
            Vec3d flatLook = new Vec3d(lookVec.x, 0.0, lookVec.z).normalize();
            return Double.compare(dir2.dotProduct(flatLook), dir1.dotProduct(flatLook));
        });
        HashMap<Long, TrailChunkFlowState> trailFlowStateCache = new HashMap<Long, TrailChunkFlowState>();
        LinkedHashMap<Long, PortalPreview> viablePreviews = new LinkedHashMap<Long, PortalPreview>();
        Iterator iterator = candidates.iterator();
        while (iterator.hasNext()) {
            PortalSite selectedSite;
            long key2 = (Long)iterator.next();
            if (viablePreviews.size() >= 5) break;
            if (this.getTrailLavaRejection(key2, requiredTrailWidth, trailFlowStateCache) != null || this.findNearbyPortal(key2) != null || (selectedSite = this.findPortalSite(ChunkPos.getPackedX((long)key2), ChunkPos.getPackedZ((long)key2))) == null || !this.isPortalSiteDistinct(selectedSite, viablePreviews.values())) continue;
            TrailEra era = this.detectClusterEra(key2);
            BlockPos netherPos = selectedSite.base();
            BlockPos overworldTarget = new BlockPos(netherPos.getX() * 8, netherPos.getY(), netherPos.getZ() * 8);
            viablePreviews.put(key2, new PortalPreview(selectedSite, era, overworldTarget));
        }
        Long l = primaryKey = this.activePortalSkipKey != null && this.portalPreviews.containsKey(this.activePortalSkipKey) ? this.activePortalSkipKey : (Long)viablePreviews.keySet().stream().findFirst().orElse(null);
        if (primaryKey == null) {
            this.portalPreviews.clear();
            return;
        }
        boolean newPrimary = !this.portalPreviews.containsKey(primaryKey);
        PortalPreview primaryPreview = (PortalPreview)viablePreviews.get(primaryKey);
        this.activePortalSkipKey = primaryKey;
        if (newPrimary) {
            this.triggerAlerts();
            this.portalSkipIdleTicksRemaining = (Integer)this.portalHoldTicks.get();
            this.activePreviewValidationTicksRemaining = 10;
        }
        if (primaryPreview == null) {
            primaryPreview = this.portalPreviews.get(primaryKey);
        }
        HashMap<Long, TimedPortalPreview> retainedAlternatives = new HashMap<Long, TimedPortalPreview>();
        for (Map.Entry entry : viablePreviews.entrySet()) {
            TimedPortalPreview existing;
            int ticksRemaining;
            if (((Long)entry.getKey()).equals(primaryKey) || retainedAlternatives.size() >= 4 || (ticksRemaining = (existing = this.alternativePortalPreviews.get(entry.getKey())) == null ? ((Integer)this.portalHoldTicks.get()).intValue() : existing.ticksRemaining()) <= 0) continue;
            retainedAlternatives.put((Long)entry.getKey(), new TimedPortalPreview((PortalPreview)entry.getValue(), ticksRemaining));
        }
        this.alternativePortalPreviews.keySet().retainAll(retainedAlternatives.keySet());
        this.alternativePortalPreviews.putAll(retainedAlternatives);
        this.portalPreviews.clear();
        this.portalPreviews.put(primaryKey, primaryPreview);
    }

    private boolean isPortalSiteDistinct(PortalSite candidate, Iterable<PortalPreview> retained) {
        BlockPos candidateBase = candidate.base();
        long minimumDistanceSquared = 256L;
        for (PortalPreview preview : retained) {
            long dz;
            BlockPos retainedBase = preview.site().base();
            long dx = (long)candidateBase.getX() - (long)retainedBase.getX();
            if (dx * dx + (dz = (long)candidateBase.getZ() - (long)retainedBase.getZ()) * dz >= minimumDistanceSquared) continue;
            return false;
        }
        return true;
    }

    private boolean hasFullPortalTrailWidth(int centerChunkX, int centerChunkZ, int width, LongSet highlights) {
        int startOffset;
        for (int xOffset = startOffset = -(width / 2); xOffset < startOffset + width; ++xOffset) {
            for (int zOffset = startOffset; zOffset < startOffset + width; ++zOffset) {
                if (highlights.contains(ChunkPos.toLong((int)(centerChunkX + xOffset), (int)(centerChunkZ + zOffset)))) continue;
                return false;
            }
        }
        return true;
    }

    private String getTrailLavaRejection(long centerChunkKey, int width, Map<Long, TrailChunkFlowState> stateCache) {
        int startOffset;
        int centerChunkX = ChunkPos.getPackedX((long)centerChunkKey);
        int centerChunkZ = ChunkPos.getPackedZ((long)centerChunkKey);
        long now = System.nanoTime();
        for (int xOffset = startOffset = -(width / 2); xOffset < startOffset + width; ++xOffset) {
            for (int zOffset = startOffset; zOffset < startOffset + width; ++zOffset) {
                String rejection = this.checkTrailChunkForFlow(centerChunkX + xOffset, centerChunkZ + zOffset, now, stateCache);
                if (rejection == null) continue;
                return rejection;
            }
        }
        return null;
    }

    private String checkTrailChunkForFlow(int chunkX, int chunkZ, long now, Map<Long, TrailChunkFlowState> stateCache) {
        long chunkKey = ChunkPos.toLong((int)chunkX, (int)chunkZ);
        TrailChunkFlowState state = stateCache.get(chunkKey);
        if (state == null) {
            if (!this.mc.world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) {
                state = TrailChunkFlowState.UNLOADED;
            } else {
                long lastFlowUpdate = this.lastFlowingLavaUpdateNanos.getOrDefault(chunkKey, 0L);
                if (lastFlowUpdate > 0L && now - lastFlowUpdate < 3000000000L) {
                    state = TrailChunkFlowState.SETTLING;
                } else {
                    WorldChunk chunk = this.mc.world.getChunk(chunkX, chunkZ);
                    if (this.lavaColumnBoxesByChunk.containsKey(chunk.getPos())) {
                        state = TrailChunkFlowState.FLOWING;
                    } else {
                        state = TrailChunkFlowState.CLEAR;
                        for (ChunkSection section : chunk.getSectionArray()) {
                            if (section == null || section.isEmpty() || !section.hasAny(blockState -> {
                                FluidState fluid = blockState.getFluidState();
                                return fluid.isIn(FluidTags.LAVA) && !fluid.isStill();
                            })) continue;
                            state = TrailChunkFlowState.FLOWING;
                            break;
                        }
                    }
                }
            }
            stateCache.put(chunkKey, state);
        }
        if (state == TrailChunkFlowState.UNLOADED || state == TrailChunkFlowState.SETTLING) {
            return "unsettled lava";
        }
        if (state == TrailChunkFlowState.FLOWING) {
            return "flowing lava";
        }
        return null;
    }

    private void triggerAlerts() {
        if (!((Boolean)this.alertsEnabled.get()).booleanValue() || this.mc.player == null) {
            return;
        }
        try {
            SoundEvent event = switch (((AlertSound)((Object)this.alertSound.get())).ordinal()) {
                case 1 -> SoundEvents.BLOCK_PORTAL_TRIGGER;
                case 2 -> (SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_PLING.value();
                case 3 -> SoundEvents.ENTITY_VILLAGER_YES;
                default -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            };
            this.mc.world.playSound((Entity)this.mc.player, this.mc.player.getBlockPos(), event, SoundCategory.PLAYERS, (float)((Double)this.soundVolume.get()).doubleValue(), (float)((Double)this.soundPitch.get()).doubleValue());
        }
        catch (Exception exception) {
            // empty catch block
        }
        try {
            this.mc.inGameHud.getChatHud().addMessage((Text)Text.literal((String)"\u00a76[Skipper] \u00a7aForward Portal Skip locked ahead!"));
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private BlockPos findNearbyPortal(long chunkKey) {
        int centerX = ChunkPos.getPackedX((long)chunkKey) * 16 + 8;
        int centerZ = ChunkPos.getPackedZ((long)chunkKey) * 16 + 8;
        int spacing = (Integer)this.minPortalSpacing.get();
        long spacingSquared = (long)spacing * (long)spacing;
        double px = this.mc.player.getX();
        double py = this.mc.player.getY();
        double pz = this.mc.player.getZ();
        for (Set<BlockPos> portalBlocks : this.portalBlocksByChunk.values()) {
            for (BlockPos portal : portalBlocks) {
                long dz;
                long dx;
                if (this.netherReentryTicksRemaining > 0 && PortalSkipFinder.squaredDistanceTo(portal, px, py, pz) <= 256.0 || (dx = (long)portal.getX() - (long)centerX) * dx + (dz = (long)portal.getZ() - (long)centerZ) * dz > spacingSquared) continue;
                return portal;
            }
        }
        return null;
    }

    private void scanPortalBlocks(WorldChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        ConcurrentHashMap.KeySetView portalBlocks = ConcurrentHashMap.newKeySet();
        ChunkSection[] sections = chunk.getSectionArray();
        int bottomSectionCoord = chunk.getBottomY() >> 4;
        for (int sectionIndex = 0; sectionIndex < sections.length; ++sectionIndex) {
            ChunkSection section = sections[sectionIndex];
            if (section == null || section.isEmpty() || !section.hasAny(state -> state.isOf(Blocks.NETHER_PORTAL))) continue;
            int sectionMinY = bottomSectionCoord + sectionIndex << 4;
            for (int x = 0; x < 16; ++x) {
                for (int y = 0; y < 16; ++y) {
                    for (int z = 0; z < 16; ++z) {
                        if (!section.getBlockState(x, y, z).isOf(Blocks.NETHER_PORTAL)) continue;
                        portalBlocks.add(new BlockPos(chunkPos.getStartX() + x, sectionMinY + y, chunkPos.getStartZ() + z));
                    }
                }
            }
        }
        if (portalBlocks.isEmpty()) {
            this.portalBlocksByChunk.remove(chunkPos);
        } else {
            this.portalBlocksByChunk.put(chunkPos, portalBlocks);
        }
    }

    private void updatePortalBlockIndex(BlockPos pos, BlockState state) {
        ChunkPos chunkPos = new ChunkPos(pos);
        if (state.isOf(Blocks.NETHER_PORTAL)) {
            this.portalBlocksByChunk.computeIfAbsent(chunkPos, ignored -> ConcurrentHashMap.newKeySet()).add(pos.toImmutable());
            return;
        }
        Set<BlockPos> portalBlocks = this.portalBlocksByChunk.get(chunkPos);
        if (portalBlocks == null) {
            return;
        }
        portalBlocks.remove(pos);
        if (portalBlocks.isEmpty()) {
            this.portalBlocksByChunk.remove(chunkPos, portalBlocks);
        }
    }

    private void markPortalSkipCompleted(BlockPos portalBlock) {
        for (Map.Entry<Long, PortalPreview> entry : this.portalPreviews.entrySet()) {
            if (!this.portalBlockIsInsidePreview(portalBlock, entry.getValue().site())) continue;
            this.completePortalPreview(entry.getKey(), true);
            return;
        }
        for (Map.Entry<Long, TimedPortalPreview> entry : this.alternativePortalPreviews.entrySet()) {
            if (!this.portalBlockIsInsidePreview(portalBlock, (entry.getValue()).preview().site())) continue;
            this.completePortalPreview(entry.getKey(), false);
            return;
        }
    }

    private boolean portalBlockIsInsidePreview(BlockPos portalBlock, PortalSite site) {
        BlockPos base = site.base();
        return portalBlock.getY() >= base.getY() && portalBlock.getY() < base.getY() + 4 && (site.axis() == Direction.Axis.X ? portalBlock.getZ() == base.getZ() && portalBlock.getX() >= base.getX() + 1 && portalBlock.getX() <= base.getX() + 2 : portalBlock.getX() == base.getX() && portalBlock.getZ() >= base.getZ() + 1 && portalBlock.getZ() <= base.getZ() + 2);
    }

    private void completePortalPreview(long key, boolean wasPrimary) {
        this.completedPortalSkips.add(key);
        this.portalPreviews.remove(key);
        this.alternativePortalPreviews.remove(key);
        if (this.activePortalSkipKey != null && key == this.activePortalSkipKey) {
            this.activePortalSkipKey = null;
        }
        if (wasPrimary) {
            this.portalSkipIdleTicksRemaining = (Integer)this.portalHoldTicks.get();
            this.activePreviewValidationTicksRemaining = 0;
        }
    }

    private void detectCompletedPortalPreview() {
        for (Map.Entry<Long, PortalPreview> entry : this.portalPreviews.entrySet()) {
            if (!this.detectPortalInPreview(entry.getKey(), entry.getValue())) continue;
            return;
        }
        for (Map.Entry<Long, TimedPortalPreview> entry : this.alternativePortalPreviews.entrySet()) {
            if (!this.detectPortalInPreview(entry.getKey(), (entry.getValue()).preview())) continue;
            return;
        }
    }

    private boolean detectPortalInPreview(long key, PortalPreview preview) {
        PortalSite site = preview.site();
        BlockPos base = site.base();
        for (int horizontal = 1; horizontal <= 2; ++horizontal) {
            for (int y = 1; y <= 3; ++y) {
                BlockPos interior = new BlockPos(base.getX() + (site.axis() == Direction.Axis.X ? horizontal : 0), base.getY() + y, base.getZ() + (site.axis() == Direction.Axis.Z ? horizontal : 0));
                if (!this.mc.world.getBlockState(interior).isOf(Blocks.NETHER_PORTAL)) continue;
                this.completePortalPreview(key, this.portalPreviews.containsKey(key));
                return true;
            }
        }
        return false;
    }

    private void validateActivePortalPreview() {
        Map.Entry activePreview = this.portalPreviews.entrySet().stream().findFirst().orElse(null);
        if (activePreview == null) {
            return;
        }
        long previewKey = (Long)activePreview.getKey();
        Object detector = this.getPortalSkipDetectionModule();
        if (detector == null || !PortalSkipFinder.isXaeroModuleEnabled(detector) || this.isPortalPreviewUnsafe(previewKey, (PortalPreview)activePreview.getValue())) {
            this.portalPreviews.remove(previewKey);
            if (this.activePortalSkipKey != null && previewKey == this.activePortalSkipKey) {
                this.activePortalSkipKey = null;
            }
            this.portalSkipIdleTicksRemaining = 0;
        }
    }

    private PortalSite findPortalSite(int centerChunkX, int centerChunkZ) {
        int centerX = centerChunkX * 16 + 8;
        int centerZ = centerChunkZ * 16 + 8;
        for (int horizontalRadius = 0; horizontalRadius <= 6; ++horizontalRadius) {
            for (int dx = -horizontalRadius; dx <= horizontalRadius; ++dx) {
                for (int dz = -horizontalRadius; dz <= horizontalRadius; ++dz) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != horizontalRadius) continue;
                    for (int baseY = 32; baseY <= 116; baseY += 2) {
                        BlockPos base = new BlockPos(centerX + dx, baseY, centerZ + dz);
                        if (this.isLavaSafePortalSite(base, Direction.Axis.X)) {
                            return new PortalSite(base, Direction.Axis.X);
                        }
                        if (!this.isLavaSafePortalSite(base, Direction.Axis.Z)) continue;
                        return new PortalSite(base, Direction.Axis.Z);
                    }
                }
            }
        }
        return null;
    }

    private boolean isLavaSafePortalSite(BlockPos base, Direction.Axis axis) {
        int bottomY = this.mc.world.getBottomY();
        int topYExclusive = bottomY + this.mc.world.getHeight();
        if (base.getY() <= bottomY || base.getY() + 4 >= topYExclusive) {
            return false;
        }
        for (int horizontal = 0; horizontal < 4; ++horizontal) {
            int x = base.getX() + (axis == Direction.Axis.X ? horizontal : 0);
            int z = base.getZ() + (axis == Direction.Axis.Z ? horizontal : 0);
            BlockPos floor = new BlockPos(x, base.getY() - 1, z);
            if (!this.isChunkLoaded(floor)) {
                return false;
            }
            BlockState floorState = this.mc.world.getBlockState(floor);
            if (!floorState.isSideSolidFullSquare((BlockView)this.mc.world, floor, Direction.UP)) {
                return false;
            }
            if (this.mc.world.getFluidState(floor).isIn(FluidTags.LAVA)) {
                return false;
            }
            for (int y = 0; y < 5; ++y) {
                BlockPos frameOrInterior = new BlockPos(x, base.getY() + y, z);
                if (!this.isChunkLoaded(frameOrInterior)) {
                    return false;
                }
                if (this.mc.world.getFluidState(frameOrInterior).isIn(FluidTags.LAVA)) {
                    return false;
                }
                if (this.mc.world.getBlockState(frameOrInterior).isReplaceable()) continue;
                return false;
            }
        }
        for (int dx = -2; dx <= 5; ++dx) {
            for (int dz = -2; dz <= 5; ++dz) {
                for (int dy = -1; dy <= 5; ++dy) {
                    int checkX = base.getX() + (axis == Direction.Axis.X ? dx : dz);
                    int checkZ = base.getZ() + (axis == Direction.Axis.Z ? dz : dx);
                    BlockPos checkPos = new BlockPos(checkX, base.getY() + dy, checkZ);
                    if (!this.isChunkLoaded(checkPos)) {
                        return false;
                    }
                    FluidState fs = this.mc.world.getFluidState(checkPos);
                    if (!fs.isIn(FluidTags.LAVA) || fs.isStill()) continue;
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isChunkLoaded(BlockPos pos) {
        return this.mc.world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4);
    }

    private void scanLavaChunk(Chunk chunk) {
        if (chunk == null || this.mc.player == null || this.mc.world == null) {
            return;
        }
        ChunkPos cp = chunk.getPos();
        if (this.isNaturalBasaltSpring(chunk)) {
            this.lavaColumnBoxesByChunk.remove(cp);
            return;
        }
        int vRadius = (Integer)this.verticalRadius.get();
        int playerY = (int)this.mc.player.getY();
        int bottomY = this.mc.world.getBottomY();
        int minY = Math.max(bottomY, playerY - vRadius);
        int maxY = Math.min(bottomY + this.mc.world.getHeight(), playerY + vRadius);
        int bottomSectionCoord = chunk.getBottomY() >> 4;
        HashSet<BlockPos> fallTips = new HashSet<BlockPos>();
        ChunkSection[] sections = chunk.getSectionArray();
        for (int i = 0; i < sections.length; ++i) {
            int sectionMinY;
            ChunkSection section = sections[i];
            if (section == null || section.isEmpty() || (sectionMinY = bottomSectionCoord + i << 4) + 15 < minY || sectionMinY > maxY || !section.hasAny(s -> s.getFluidState().isIn(FluidTags.LAVA))) continue;
            for (int x = 0; x < 16; ++x) {
                for (int y = 0; y < 16; ++y) {
                    for (int z = 0; z < 16; ++z) {
                        BlockPos pos;
                        FluidState fs;
                        int worldY = sectionMinY + y;
                        if (worldY < minY || worldY > maxY || !(fs = section.getBlockState(x, y, z).getFluidState()).isIn(FluidTags.LAVA) || !fs.contains((Property)Properties.FALLING) || !((Boolean)fs.get((Property)Properties.FALLING)).booleanValue() || this.isFalling((pos = new BlockPos(cp.getStartX() + x, worldY, cp.getStartZ() + z)).down())) continue;
                        fallTips.add(pos);
                    }
                }
            }
        }
        HashSet<BlockPos> allValidFallBlocks = new HashSet<BlockPos>();
        HashSet<BlockPos> visitedInScan = new HashSet<BlockPos>();
        for (BlockPos tip : fallTips) {
            if (visitedInScan.contains(tip)) continue;
            HashSet<BlockPos> currentFall = new HashSet<BlockPos>();
            this.bfsLavaFall(tip, currentFall, visitedInScan);
            if (currentFall.isEmpty()) continue;
            int fallMinY = currentFall.stream().mapToInt(Vec3i::getY).min().orElse(0);
            int fallMaxY = currentFall.stream().mapToInt(Vec3i::getY).max().orElse(0);
            if (fallMaxY - fallMinY + 1 < (Integer)this.minFallHeight.get()) continue;
            for (BlockPos pos : currentFall) {
                FluidState fs = this.mc.world.getFluidState(pos);
                if (!fs.isIn(FluidTags.LAVA) || fs.isStill()) continue;
                allValidFallBlocks.add(pos);
            }
        }
        if (allValidFallBlocks.isEmpty()) {
            this.lavaColumnBoxesByChunk.remove(cp);
            return;
        }
        HashMap<Long, List<Integer>> columns = new HashMap<Long, List<Integer>>();
        for (BlockPos pos : allValidFallBlocks) {
            long key = (long)pos.getX() & 0xFFFFFFFFL | (long)pos.getZ() << 32;
            columns.computeIfAbsent(key, k -> new ArrayList<>()).add(pos.getY());
        }
        ArrayList<Box> mergedBoxes = new ArrayList<Box>();
        for (Map.Entry<Long, List<Integer>> colEntry : columns.entrySet()) {
            int startY;
            List<Integer> yCoords = colEntry.getValue();
            yCoords.sort(Integer::compareTo);
            long packed = colEntry.getKey();
            int x = (int)(packed & 0xFFFFFFFFL);
            int z = (int)(packed >>> 32);
            int prevY = startY = yCoords.get(0);
            for (int i = 1; i < yCoords.size(); ++i) {
                int y = yCoords.get(i);
                if (y == prevY + 1) {
                    prevY = y;
                    continue;
                }
                mergedBoxes.add(new Box((double)x, (double)startY, (double)z, (double)x + 1.0, (double)prevY + 1.0, (double)z + 1.0));
                startY = y;
                prevY = y;
            }
            mergedBoxes.add(new Box((double)x, (double)startY, (double)z, (double)x + 1.0, (double)prevY + 1.0, (double)z + 1.0));
        }
        this.lavaColumnBoxesByChunk.put(cp, mergedBoxes);
    }

    private boolean isNaturalBasaltSpring(Chunk chunk) {
        int basaltCount = 0;
        for (ChunkSection section : chunk.getSectionArray()) {
            if (section == null || section.isEmpty() || !section.hasAny(s -> s.isOf(Blocks.BASALT))) continue;
            ++basaltCount;
        }
        return basaltCount >= 6;
    }

    private boolean isFalling(BlockPos pos) {
        FluidState fs = this.mc.world.getFluidState(pos);
        return fs.isIn(FluidTags.LAVA) && fs.contains((Property)Properties.FALLING) && (Boolean)fs.get((Property)Properties.FALLING) != false;
    }

    private void bfsLavaFall(BlockPos start, Set<BlockPos> result, Set<BlockPos> visited) {
        if (visited.contains(start)) {
            return;
        }
        ArrayDeque<BlockPos> queue = new ArrayDeque<BlockPos>();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty() && result.size() < 256) {
            BlockPos cur = (BlockPos)queue.poll();
            result.add(cur);
            for (BlockPos nb : new BlockPos[]{cur.north(), cur.south(), cur.east(), cur.west(), cur.down()}) {
                FluidState ns;
                if (visited.contains(nb) || !this.isChunkLoaded(nb) || !(ns = this.mc.world.getFluidState(nb)).isIn(FluidTags.LAVA) || ns.isStill()) continue;
                visited.add(nb);
                queue.add(nb);
            }
            BlockPos up = cur.up();
            if (visited.contains(up) || !this.isChunkLoaded(up) || !this.isFalling(up)) continue;
            visited.add(up);
            queue.add(up);
        }
    }

    private static synchronized void initReflection() {
        if (reflectionInitialized) {
            return;
        }
        reflectionInitialized = true;
        try {
            Class<?> managerClass = Class.forName("xaeroplus.module.ModuleManager");
            getModuleMethod = managerClass.getMethod("getModule", Class.class);
            Class<?> pncClass = Class.forName("xaeroplus.module.impl.PaletteNewChunks");
            Class<?> lncClass = Class.forName("xaeroplus.module.impl.LiquidNewChunks");
            Class<?> ocClass = Class.forName("xaeroplus.module.impl.OldChunks");
            Class<?> psdClass = Class.forName("xaeroplus.module.impl.PortalSkipDetection");
            modPaletteNewChunks = getModuleMethod.invoke(null, pncClass);
            modLiquidNewChunks = getModuleMethod.invoke(null, lncClass);
            modOldChunks = getModuleMethod.invoke(null, ocClass);
            modPortalSkipDetection = getModuleMethod.invoke(null, psdClass);
            if (modPaletteNewChunks != null) {
                methodIsEnabled = modPaletteNewChunks.getClass().getMethod("isEnabled", new Class[0]);
                methodSetEnabled = modPaletteNewChunks.getClass().getMethod("setEnabled", Boolean.TYPE);
                methodPaletteIsNewChunk = pncClass.getMethod("isNewChunk", Integer.TYPE, Integer.TYPE, RegistryKey.class);
            }
            if (modLiquidNewChunks != null) {
                methodLiquidIsNewChunk = lncClass.getMethod("isNewChunk", Integer.TYPE, Integer.TYPE, RegistryKey.class);
            }
            if (modOldChunks != null) {
                methodIsOldChunk = ocClass.getMethod("isOldChunk", Integer.TYPE, Integer.TYPE, RegistryKey.class);
                try {
                    methodIsOldChunkInverse = ocClass.getMethod("isOldChunkInverse", Integer.TYPE, Integer.TYPE, RegistryKey.class);
                }
                catch (NoSuchMethodException e) {
                    GriefKit.LOG.warn("XaeroPlus does not expose modern chunk signals", (Throwable)e);
                }
            }
            if (modPortalSkipDetection != null) {
                try {
                    methodSetPortalRadius = psdClass.getMethod("setPortalRadius", Integer.TYPE);
                }
                catch (Throwable e) {
                    // empty catch block
                }
                try {
                    methodSetSearchDelayTicks = psdClass.getMethod("setSearchDelayTicks", Integer.TYPE);
                }
                catch (Throwable e) {
                    // empty catch block
                }
                for (Method m : psdClass.getMethods()) {
                    if (m.getName().equals("getHighlightsState") && m.getParameterCount() == 1) {
                        methodGetHighlightsState = m;
                        continue;
                    }
                    if (!m.getName().equals("getHighlightsSnapshot") || m.getParameterCount() != 4) continue;
                    methodGetHighlightsSnapshot = m;
                }
            }
            Class<?> settingsClass = Class.forName("xaeroplus.settings.Settings");
            Field registryField = settingsClass.getField("REGISTRY");
            Object registry = registryField.get(null);
            Field settingField = registry.getClass().getField("liquidNewChunksOnlyAboveY0Setting");
            settingLiquidOnlyAboveY0 = settingField.get(registry);
            for (Method m : settingLiquidOnlyAboveY0.getClass().getMethods()) {
                if (!m.getName().equals("setValue") || m.getParameterCount() != 1) continue;
                methodSettingSetValue = m;
                break;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static boolean isXaeroModuleEnabled(Object module) {
        if (module == null || methodIsEnabled == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(methodIsEnabled.invoke(module, new Object[0]));
        }
        catch (Throwable ignored) {
            return false;
        }
    }

    private static void setXaeroModuleEnabled(Object module, boolean enabled) {
        if (module == null || methodSetEnabled == null) {
            return;
        }
        try {
            methodSetEnabled.invoke(module, enabled);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void syncToXaeroPlus(boolean inNether) {
        PortalSkipFinder.initReflection();
        try {
            if (!inNether) {
                if (this.xaeroPlusSyncedToNether) {
                    PortalSkipFinder.setXaeroModuleEnabled(modLiquidNewChunks, false);
                    this.xaeroPlusSyncedToNether = false;
                }
                return;
            }
            PortalSkipFinder.setXaeroModuleEnabled(modLiquidNewChunks, (Boolean)this.detectLiquidNewChunks.get());
            if (((Boolean)this.useXaeroPaletteNewChunks.get()).booleanValue()) {
                PortalSkipFinder.setXaeroModuleEnabled(modPaletteNewChunks, true);
            }
            if (((Boolean)this.classify112Blocks.get()).booleanValue()) {
                PortalSkipFinder.setXaeroModuleEnabled(modOldChunks, true);
            }
            PortalSkipFinder.setXaeroOnlyAboveY0((Boolean)this.onlyAboveY0.get());
            this.xaeroPlusSyncedToNether = true;
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void setXaeroOnlyAboveY0(boolean value) {
        if (settingLiquidOnlyAboveY0 == null || methodSettingSetValue == null) {
            return;
        }
        try {
            methodSettingSetValue.invoke(settingLiquidOnlyAboveY0, value);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private boolean isXaeroPaletteNewChunk(int chunkX, int chunkZ) {
        if (!PortalSkipFinder.isXaeroModuleEnabled(modPaletteNewChunks) || methodPaletteIsNewChunk == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(methodPaletteIsNewChunk.invoke(modPaletteNewChunks, chunkX, chunkZ, World.NETHER));
        }
        catch (Throwable ignored) {
            return false;
        }
    }

    private boolean isXaeroLiquidNewChunk(int chunkX, int chunkZ) {
        if (!PortalSkipFinder.isXaeroModuleEnabled(modLiquidNewChunks) || methodLiquidIsNewChunk == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(methodLiquidIsNewChunk.invoke(modLiquidNewChunks, chunkX, chunkZ, World.NETHER));
        }
        catch (Throwable ignored) {
            return false;
        }
    }

    private boolean isXaeroOldChunk(int chunkX, int chunkZ) {
        if (!PortalSkipFinder.isXaeroModuleEnabled(modOldChunks) || methodIsOldChunk == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(methodIsOldChunk.invoke(modOldChunks, chunkX, chunkZ, World.NETHER));
        }
        catch (Throwable ignored) {
            return false;
        }
    }

    private void syncPortalSkipDetection(boolean enabled) {
        PortalSkipFinder.initReflection();
        Object detector = modPortalSkipDetection;
        if (detector == null) {
            return;
        }
        if (enabled && !PortalSkipFinder.isXaeroModuleEnabled(detector)) {
            PortalSkipFinder.setXaeroModuleEnabled(detector, true);
        }
        try {
            if (methodSetPortalRadius != null) {
                methodSetPortalRadius.invoke(detector, this.portalRadius.get());
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            if (methodSetSearchDelayTicks != null) {
                methodSetSearchDelayTicks.invoke(detector, 1);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private Object getPortalSkipDetectionModule() {
        PortalSkipFinder.initReflection();
        return modPortalSkipDetection;
    }

    private Iterable<?> getPortalSkipHighlights(Object detector) {
        if (detector == null) {
            return Collections.emptyList();
        }
        try {
            Object highlights;
            if (methodGetHighlightsState != null) {
                Object highlights2 = methodGetHighlightsState.invoke(detector, World.NETHER);
                if (highlights2 instanceof Map) {
                    Map map = (Map)highlights2;
                    return map.keySet();
                }
            } else if (methodGetHighlightsSnapshot != null && (highlights = methodGetHighlightsSnapshot.invoke(detector, 0, 0, 0, World.NETHER)) instanceof Iterable) {
                Iterable iterable = (Iterable)highlights;
                return iterable;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return Collections.emptyList();
    }

    public int getXaeroColor(int chunkX, int chunkZ) {
        if (!this.isNether() || ((Boolean)this.nativeXaeroMapCoexistence.get()).booleanValue()) {
            return 0;
        }
        long key = ChunkPos.toLong((int)chunkX, (int)chunkZ);
        TrailEra era = this.getChunkEra(key);
        if (this.shouldSkipEra(era)) {
            return 0;
        }
        if (this.lavaColumnBoxesByChunk.containsKey(new ChunkPos(chunkX, chunkZ))) {
            return era == TrailEra.ERA_1_12 ? this.toRgba((SettingColor)this.color112.get()) : this.toRgba((SettingColor)this.color119.get());
        }
        if (era == TrailEra.ERA_MIXED_1_12_TRAIL) {
            return this.toRgba((SettingColor)this.mixed112On119Color.get());
        }
        if (era == TrailEra.ERA_1_12) {
            return this.toRgba((SettingColor)this.color112.get());
        }
        if (era == TrailEra.ERA_1_19_FRESH) {
            return this.toRgba((SettingColor)this.newChunkColor.get());
        }
        return 0;
    }

    private int toRgba(SettingColor c) {
        return (c.r & 0xFF) << 24 | (c.g & 0xFF) << 16 | (c.b & 0xFF) << 8 | c.a & 0xFF;
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        if (!((Boolean)this.render3D.get()).booleanValue() || this.mc.player == null || !this.isNether()) {
            return;
        }
        Camera camera = this.mc.gameRenderer.getCamera();
        if (camera == null) {
            return;
        }
        Vec3d camPos = MinecraftCompatCamera.position(camera);
        Box renderZone = new Box(camPos.x - 256.0, camPos.y - 256.0, camPos.z - 256.0, camPos.x + 256.0, camPos.y + 256.0, camPos.z + 256.0);
        ChunkPos playerChunk = this.mc.player.getChunkPos();
        if (((Boolean)this.portalSkipEnabled.get()).booleanValue()) {
            SettingColor portalColor;
            Box portalBox;
            BlockPos base;
            PortalPreview preview;
            int maxPreviewDistance = Math.max(48, (Integer)this.mc.options.getViewDistance().getValue() + (Integer)this.portalRadius.get() + 10);
            for (Map.Entry<Long, PortalPreview> entry : this.portalPreviews.entrySet()) {
                preview = entry.getValue();
                base = preview.site().base();
                if (PortalSkipFinder.getChunkChebyshevDistance(playerChunk, new ChunkPos(base)) > maxPreviewDistance || !renderZone.intersects(portalBox = new Box((double)base.getX(), (double)base.getY(), (double)base.getZ(), (double)(base.getX() + 4), (double)(base.getY() + 5), (double)(base.getZ() + 4)))) continue;
                portalColor = this.getEraColor(preview.era());
                this.renderGhostPortal(event, preview.site(), portalColor);
            }
            for (Map.Entry<Long, TimedPortalPreview> entry : this.alternativePortalPreviews.entrySet()) {
                preview = (entry.getValue()).preview();
                base = preview.site().base();
                if (PortalSkipFinder.getChunkChebyshevDistance(playerChunk, new ChunkPos(base)) > maxPreviewDistance || !renderZone.intersects(portalBox = new Box((double)base.getX(), (double)base.getY(), (double)base.getZ(), (double)(base.getX() + 4), (double)(base.getY() + 5), (double)(base.getZ() + 4)))) continue;
                portalColor = this.getEraColor(preview.era());
                this.renderGhostPortal(event, preview.site(), this.withAlpha(portalColor, Math.max(20, portalColor.a / 2)));
            }
        }
        if (((Boolean)this.lavaMarkerEnabled.get()).booleanValue()) {
            double px = this.mc.player.getX();
            double d = this.mc.player.getZ();
            double maxLavaDistSq = 9216.0;
            for (Map.Entry<ChunkPos, List<Box>> entry : this.lavaColumnBoxesByChunk.entrySet()) {
                TrailEra era;
                double chunkCenterDz;
                ChunkPos cp = entry.getKey();
                double chunkCenterDx = (double)cp.getStartX() + 8.0 - px;
                if (chunkCenterDx * chunkCenterDx + (chunkCenterDz = (double)cp.getStartZ() + 8.0 - d) * chunkCenterDz > 12544.0 || this.shouldSkipEra(era = this.getChunkEra(cp.toLong()))) continue;
                SettingColor markerColor = this.getEraColor(era);
                for (Box columnBox : entry.getValue()) {
                    double dx = columnBox.minX + 0.5 - px;
                    double dz = columnBox.minZ + 0.5 - d;
                    if (!(dx * dx + dz * dz <= maxLavaDistSq) || !renderZone.intersects(columnBox)) continue;
                    this.renderStyledBox(event, columnBox, markerColor);
                }
            }
        }
    }

    private SettingColor getEraColor(TrailEra era) {
        return switch (era.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> (SettingColor)this.color112.get();
            case 1 -> (SettingColor)this.mixed112On119Color.get();
            case 2, 3 -> (SettingColor)this.color119.get();
        };
    }

    private void renderGhostPortal(Render3DEvent event, PortalSite site, SettingColor color) {
        BlockPos base = site.base();
        Direction.Axis axis = site.axis();
        for (int horizontal = 0; horizontal < 4; ++horizontal) {
            int x = base.getX() + (axis == Direction.Axis.X ? horizontal : 0);
            int z = base.getZ() + (axis == Direction.Axis.Z ? horizontal : 0);
            this.renderStyledBox(event, new Box((double)x, (double)base.getY(), (double)z, (double)(x + 1), (double)(base.getY() + 1), (double)(z + 1)), color);
            this.renderStyledBox(event, new Box((double)x, (double)(base.getY() + 4), (double)z, (double)(x + 1), (double)(base.getY() + 5), (double)(z + 1)), color);
        }
        for (int y = 1; y < 4; ++y) {
            this.renderStyledBox(event, new Box((double)base.getX(), (double)(base.getY() + y), (double)base.getZ(), (double)(base.getX() + 1), (double)(base.getY() + y + 1), (double)(base.getZ() + 1)), color);
            this.renderStyledBox(event, new Box((double)(base.getX() + (axis == Direction.Axis.X ? 3 : 0)), (double)(base.getY() + y), (double)(base.getZ() + (axis == Direction.Axis.Z ? 3 : 0)), (double)(base.getX() + (axis == Direction.Axis.X ? 4 : 1)), (double)(base.getY() + y + 1), (double)(base.getZ() + (axis == Direction.Axis.Z ? 4 : 1))), color);
        }
        Box interior = axis == Direction.Axis.X ? new Box((double)(base.getX() + 1), (double)(base.getY() + 1), (double)base.getZ() + 0.45, (double)(base.getX() + 3), (double)(base.getY() + 4), (double)base.getZ() + 0.55) : new Box((double)base.getX() + 0.45, (double)(base.getY() + 1), (double)(base.getZ() + 1), (double)base.getX() + 0.55, (double)(base.getY() + 4), (double)(base.getZ() + 3));
        event.renderer.box(interior, (Color)this.withAlpha(color, Math.min(color.a, 45)), (Color)this.withAlpha(color, 0), ShapeMode.Sides, 0);
        if (((Boolean)this.showPortalBeam.get()).booleanValue()) {
            this.renderPortalBeam(event, site, color);
        }
    }

    private void renderStyledBox(Render3DEvent event, Box box, SettingColor color) {
        if (this.renderMode.get() == RenderMode.SPECTRAL) {
            event.renderer.box(box, (Color)this.withAlpha(color, (Integer)this.spectralFillAlpha.get()), (Color)color, ShapeMode.Both, 0);
        } else if (this.renderMode.get() == RenderMode.PULSE) {
            this.renderPulseBox(event, box, color);
        } else {
            this.renderGlowLayers(event, box, color);
            event.renderer.box(box, (Color)this.withAlpha(color, color.a), (Color)color, ShapeMode.Both, 0);
        }
    }

    private void renderPortalBeam(Render3DEvent event, PortalSite site, SettingColor color) {
        BlockPos base = site.base();
        double centerX = (double)base.getX() + (site.axis() == Direction.Axis.X ? 2.0 : 0.5);
        double centerZ = (double)base.getZ() + (site.axis() == Direction.Axis.Z ? 2.0 : 0.5);
        double radius = (Double)this.portalBeamRadius.get();
        int strands = (Integer)this.portalBeamStrands.get();
        double rotation = (double)(System.currentTimeMillis() % 6000L) / 6000.0 * Math.PI * 2.0;
        int worldBottom = this.mc.world.getBottomY();
        int worldTop = worldBottom + this.mc.world.getHeight();
        Box core = new Box(centerX - 0.025, (double)worldBottom, centerZ - 0.025, centerX + 0.025, (double)worldTop, centerZ + 0.025);
        event.renderer.box(core, (Color)this.withAlpha(color, Math.min(color.a, 18)), (Color)this.withAlpha(color, 0), ShapeMode.Sides, 0);
        for (int i = 0; i < strands; ++i) {
            double angle = rotation + Math.PI * 2 * (double)i / (double)strands;
            double strandX = centerX + Math.cos(angle) * radius;
            double strandZ = centerZ + Math.sin(angle) * radius;
            Box strand = new Box(strandX - 0.015, (double)worldBottom, strandZ - 0.015, strandX + 0.015, (double)worldTop, strandZ + 0.015);
            event.renderer.box(strand, (Color)this.withAlpha(color, Math.min(color.a, 35)), (Color)this.withAlpha(color, Math.min(color.a, 70)), ShapeMode.Both, 0);
        }
    }

    private void renderGlowLayers(Render3DEvent event, Box box, SettingColor color) {
        int layers = (Integer)this.glowLayers.get();
        double spread = (Double)this.glowSpread.get();
        for (int i = layers; i >= 1; --i) {
            double expansion = spread * (double)i;
            int layerAlpha = Math.max(4, (int)(40.0 * (1.0 - (double)(i - 1) / (double)layers)));
            event.renderer.box(box.expand(expansion), (Color)this.withAlpha(color, layerAlpha), (Color)this.withAlpha(color, 0), ShapeMode.Sides, 0);
        }
    }

    private void renderPulseBox(Render3DEvent event, Box box, SettingColor base) {
        double t = (double)System.currentTimeMillis() / 1000.0;
        float f = (float)((Math.sin(t * Math.PI * 2.0) + 1.0) * 0.5);
        int minAlpha = Math.min((Integer)this.pulseMinAlpha.get(), (Integer)this.pulseMaxAlpha.get());
        int maxAlpha = Math.max((Integer)this.pulseMinAlpha.get(), (Integer)this.pulseMaxAlpha.get());
        int pa = Math.min(maxAlpha, Math.max(minAlpha, (int)((float)minAlpha + (float)(maxAlpha - minAlpha) * f)));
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

    private SettingColor withAlpha(SettingColor color, int alpha) {
        return new SettingColor(color.r, color.g, color.b, Math.min(255, Math.max(0, alpha)));
    }

    private static /* synthetic */ boolean lambda$scanPortalSkipCandidates$0(LongSet currentHighlights, Long key) {
        return !currentHighlights.contains(key.longValue());
    }

    public static enum TrackingFocus {
        ALL,
        PURE_1_12,
        PURE_1_19,
        MIXED;

    }

    public static enum AlertSound {
        ExperienceOrb,
        Portal,
        NoteBlock,
        VillagerYes;

    }

    public static enum RenderMode {
        GLOW,
        SPECTRAL,
        PULSE;

    }

    private record PortalPreview(PortalSite site, TrailEra era, BlockPos overworldTarget) {
    }

    private record PortalSite(BlockPos base, Direction.Axis axis) {
    }

    private static final class PreviewWaypoint {
        private final XaeroMinimapWaypoints.Handle handle;
        private int missingTicks;

        private PreviewWaypoint(XaeroMinimapWaypoints.Handle handle) {
            this.handle = handle;
        }

        private XaeroMinimapWaypoints.Handle handle() {
            return this.handle;
        }
    }

    private record TimedPortalPreview(PortalPreview preview, int ticksRemaining) {
    }

    public static enum TrailEra {
        ERA_1_12,
        ERA_MIXED_1_12_TRAIL,
        ERA_1_19_TRAIL,
        ERA_1_19_FRESH;

    }

    public static final class TrailDataException
    extends RuntimeException {
        public TrailDataException(ReflectiveOperationException cause) {
            super("Could not read XaeroPlus trail data", cause);
        }
    }

    private static enum TrailChunkFlowState {
        CLEAR,
        FLOWING,
        SETTLING,
        UNLOADED;

    }
}

