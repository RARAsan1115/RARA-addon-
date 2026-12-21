/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.MeteorClient
 *  meteordevelopment.meteorclient.events.game.GameJoinedEvent
 *  meteordevelopment.meteorclient.events.game.GameLeftEvent
 *  meteordevelopment.meteorclient.events.game.OpenScreenEvent
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Receive
 *  meteordevelopment.meteorclient.events.packets.PacketEvent$Send
 *  meteordevelopment.meteorclient.events.render.Render3DEvent
 *  meteordevelopment.meteorclient.events.world.TickEvent$Post
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.renderer.ShapeMode
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.ColorSetting$Builder
 *  meteordevelopment.meteorclient.settings.DoubleSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.ItemListSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.meteorclient.utils.render.color.Color
 *  meteordevelopment.meteorclient.utils.render.color.SettingColor
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockState
 *  net.minecraft.block.Blocks
 *  net.minecraft.block.ChestBlock
 *  net.minecraft.block.ShulkerBoxBlock
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.enums.ChestType
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.GenericContainerScreen
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  net.minecraft.client.gui.screen.ingame.InventoryScreen
 *  net.minecraft.component.DataComponentTypes
 *  net.minecraft.component.type.ContainerComponent
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket
 *  net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket
 *  net.minecraft.network.packet.s2c.play.InventoryS2CPacket
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.sound.SoundEvents
 *  net.minecraft.state.property.Property
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.world.BlockView
 *  net.minecraft.world.chunk.ChunkStatus
 *  net.minecraft.world.chunk.WorldChunk
 */
package com.griefkit.modules;

import com.griefkit.GriefKit;
import com.griefkit.helpers.ContainerAutoOpener;
import com.griefkit.hud.HudTracking;
import com.griefkit.hud.LootLensHud;
import com.griefkit.render.RenderCompat;
import com.griefkit.utils.MinecraftCompat;
import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.ItemListSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;

public class LootLens
extends Module {
    private final Map<BlockPos, StorageType> containers = new HashMap<BlockPos, StorageType>();
    private final Set<BlockPos> inventoryCheckedContainers = new HashSet<BlockPos>();
    private final Set<BlockPos> scannedByScanner = new HashSet<BlockPos>();
    private final Set<BlockPos> shulkerContainers = new HashSet<BlockPos>();
    private final Map<BlockPos, LootCounts> checkedLootCounts = new HashMap<BlockPos, LootCounts>();
    private BlockPos lastOpenedContainer = null;
    private BlockPos lastInteractedContainer = null;
    private boolean inventoryReady = false;
    private boolean shulkerSummarySent = false;
    private String lastDimension = "";
    private static final int DIMENSION_CHANGE_COOLDOWN_TICKS = 40;
    private int dimensionChangeCooldown = 0;
    private static final int CLEANUP_INTERVAL = 40;
    private int cleanupTimer = 0;
    private boolean hudTracking = false;
    private final ContainerAutoOpener autoOpener = new ContainerAutoOpener();
    private int autoCloseTimer = 0;
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();
    private final SettingGroup sgStorage = this.settings.createGroup("Storage");
    private final SettingGroup sgBeam = this.settings.createGroup("Beam");
    private final Setting<Integer> range = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("range")).description("Container detection range in blocks.")).defaultValue(128)).min(16).max(512).sliderMin(32).sliderMax(256).build());
    private final Setting<Boolean> notification = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("notification")).description("Send chat messages and play sound when shulkers are found.")).defaultValue(true)).build());
    private final Setting<List<Item>> customItems = this.sgGeneral.add((Setting)((ItemListSetting.Builder)((ItemListSetting.Builder)((ItemListSetting.Builder)new ItemListSetting.Builder().name("custom-items")).description("Additional items to highlight in single chests and barrels; double chests require shulkers.")).defaultValue(List.of(Items.ENCHANTED_GOLDEN_APPLE, Items.ELYTRA))).build());
    private final Setting<Boolean> ignoreEmptyShulkers = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("ignore-empty-shulkers")).description("Ignore empty shulker items found inside containers.")).defaultValue(true)).onChanged(ignored -> this.refreshCheckedLoot())).build());
    private final Setting<Boolean> autoopen = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("autoopen")).description("Automatically opens nearby storage containers using ShulkerDumper's container-opening system. Each container is opened only once.")).defaultValue(false)).build());
    private final Setting<Integer> autoopenRange = this.sgGeneral.add(
        new IntSetting.Builder()
            .name("autoopen-range")
            .description("Range in blocks for automatically opening nearby containers.")
            .defaultValue(5)
            .min(1)
            .max(10)
            .sliderRange(1, 10)
            .visible(() -> this.autoopen.get())
            .build()
    );
    private final Setting<RenderMode> renderMode = this.sgGeneral.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("render-mode")).description("GLOW = layered bloom boxes. SPECTRAL = subtle fill. PULSE = fading in/out highlight.")).defaultValue(RenderMode.GLOW)).build());
    private final Setting<Integer> glowLayers = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("glow-layers")).description("Number of bloom layers rendered around each container.")).defaultValue(4)).min(1).sliderMax(8).visible(() -> this.renderMode.get() == RenderMode.GLOW || this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<Double> glowSpread = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("glow-spread")).description("How far each bloom layer expands outward (in blocks).")).defaultValue(0.04).min(0.01).sliderMax(0.15).visible(() -> this.renderMode.get() == RenderMode.GLOW || this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<Integer> glowBaseAlpha = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("glow-base-alpha")).description("Alpha of the innermost glow layer (0-255).")).defaultValue(60)).min(10).sliderMax(150).visible(() -> this.renderMode.get() == RenderMode.GLOW)).build());
    private final Setting<Integer> spectralFillAlpha = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("spectral-fill-alpha")).description("Fill alpha for block containers in SPECTRAL mode (0 = invisible, 40 = subtle).")).defaultValue(40)).min(0).max(200).sliderMax(120).visible(() -> this.renderMode.get() == RenderMode.SPECTRAL)).build());
    private final Setting<Boolean> spectralOutline = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("spectral-outline")).description("Draw a crisp outline around block containers in SPECTRAL mode.")).defaultValue(true)).visible(() -> this.renderMode.get() == RenderMode.SPECTRAL)).build());
    private final Setting<Double> pulseSpeed = this.sgGeneral.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("pulse-speed")).description("Pulse cycle speed. 1.0 = one full fade in/out per second.")).defaultValue(1.0).min(0.1).max(5.0).sliderMax(3.0).visible(() -> this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<Integer> pulseMinAlpha = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("pulse-min-alpha")).description("Lowest alpha reached during the pulse (0 = invisible).")).defaultValue(15)).min(0).max(255).sliderMax(100).visible(() -> this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<Integer> pulseMaxAlpha = this.sgGeneral.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("pulse-max-alpha")).description("Peak alpha reached during the pulse.")).defaultValue(220)).min(0).max(255).sliderMax(255).visible(() -> this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<Boolean> pulseBeams = this.sgGeneral.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("pulse-beams")).description("Also pulse the beam opacity in sync with the highlights.")).defaultValue(true)).visible(() -> this.renderMode.get() == RenderMode.PULSE)).build());
    private final Setting<BeamStyle> beamStyle = this.sgBeam.add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("beam-style")).description("BOX = simple axis-aligned box beam. GUARDIAN = spinning guardian-style beam.")).defaultValue(BeamStyle.GUARDIAN)).build());
    private final Setting<Integer> beamWidth = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("beam-width")).description("Box beam width (in hundredths of a block).")).defaultValue(15)).min(5).max(50).sliderMin(5).sliderMax(50).visible(() -> this.beamStyle.get() == BeamStyle.BOX)).build());
    private final Setting<Boolean> mergeBeams = this.sgBeam.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("merge-beams")).description("Merge beams for nearby shulker containers to reduce clutter.")).defaultValue(true)).build());
    private final Setting<Double> mergeDistance = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("merge-distance")).description("Distance within which beams are merged.")).defaultValue(2.0).min(0.0).sliderMax(10.0).visible(() -> this.mergeBeams.get())).build());
    private final Setting<Double> guardianBeamRadius = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("guardian-radius")).description("Radius of the guardian beam strands from centre (blocks).")).defaultValue(0.08).min(0.01).max(0.6).sliderMax(0.3).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Integer> guardianStrands = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("guardian-strands")).description("Number of spinning flat quads that make up the beam (2-8).")).defaultValue(4)).min(2).max(8).sliderMax(8).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Double> guardianSpinSpeed = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("guardian-spin-speed")).description("How fast the beam rotates. 1.0 = one full revolution every ~6 seconds.")).defaultValue(1.0).min(0.1).max(5.0).sliderMax(3.0).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Integer> guardianCoreAlpha = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("guardian-core-alpha")).description("Alpha of the solid centre core of the guardian beam (0 = no core).")).defaultValue(90)).min(0).max(255).sliderMax(200).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Integer> guardianStrandAlpha = this.sgBeam.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("guardian-strand-alpha")).description("Alpha of the outer spinning strands.")).defaultValue(160)).min(10).max(255).sliderMax(255).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Boolean> guardianGlow = this.sgBeam.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("guardian-glow")).description("Add a soft bloom halo around the guardian beam.")).defaultValue(true)).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN)).build());
    private final Setting<Double> guardianGlowRadius = this.sgBeam.add((Setting)((DoubleSetting.Builder)((DoubleSetting.Builder)((DoubleSetting.Builder)new DoubleSetting.Builder().name("guardian-glow-radius")).description("Radius of the bloom halo around the guardian beam.")).defaultValue(0.18).min(0.02).max(1.0).sliderMax(0.5).visible(() -> this.beamStyle.get() == BeamStyle.GUARDIAN && (Boolean)this.guardianGlow.get() != false)).build());
    private final Setting<Boolean> scanChests = this.sgStorage.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("chests")).description("Detect chests and trapped chests.")).defaultValue(true)).onChanged(v -> {
        if (!v.booleanValue()) {
            this.removeContainersOfType(StorageType.CHEST);
            this.removeContainersOfType(StorageType.TRAPPED_CHEST);
        }
    })).build());
    private final Setting<SettingColor> chestColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("chest-color")).defaultValue(new SettingColor(255, 215, 0, 200)).visible(() -> this.scanChests.get())).build());
    private final Setting<Boolean> scanBarrels = this.sgStorage.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("barrels")).description("Detect barrels.")).defaultValue(true)).onChanged(v -> {
        if (!v.booleanValue()) {
            this.removeContainersOfType(StorageType.BARREL);
        }
    })).build());
    private final Setting<SettingColor> barrelColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("barrel-color")).defaultValue(new SettingColor(139, 69, 19, 200)).visible(() -> this.scanBarrels.get())).build());
    private final Setting<Boolean> scanShulkerBoxes = this.sgStorage.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("shulker-boxes")).description("Detect shulker boxes placed in the world.")).defaultValue(true)).onChanged(v -> {
        if (!v.booleanValue()) {
            this.removeContainersOfType(StorageType.SHULKER_BOX);
        }
    })).build());
    private final Setting<SettingColor> shulkerBoxColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("shulker-box-color")).defaultValue(new SettingColor(160, 32, 240, 200)).visible(() -> this.scanShulkerBoxes.get())).build());
    private final Setting<Boolean> scanEnderChests = this.sgStorage.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("ender-chests")).description("Detect ender chests.")).defaultValue(true)).onChanged(v -> {
        if (!v.booleanValue()) {
            this.removeContainersOfType(StorageType.ENDER_CHEST);
        }
    })).build());
    private final Setting<SettingColor> enderChestColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("ender-chest-color")).defaultValue(new SettingColor(75, 0, 130, 200)).visible(() -> this.scanEnderChests.get())).build());
    private final Setting<SettingColor> shulkerFoundColor = this.sgStorage.add((Setting)((ColorSetting.Builder)((ColorSetting.Builder)new ColorSetting.Builder().name("shulker-found-color")).description("Bright color for containers confirmed to hold shulkers or eligible custom items.")).defaultValue(new SettingColor(0, 255, 80, 255)).build());

    public LootLens() {
        super(Categories.Render, "loot-lens", "Highlights storage containers confirmed to hold shulkers or custom items.");
        MeteorClient.EVENT_BUS.subscribe((Object)new HudTracker());
    }

    public void onActivate() {
        if (this.hudTracking && HudTracking.isEnabled(LootLensHud.class)) {
            return;
        }
        this.startTracking();
    }

    private void startTracking() {
        this.clearAllState();
        this.dimensionChangeCooldown = 0;
        if (this.mc.player != null && this.mc.world != null && this.mc.world.getRegistryKey() != null) {
            this.lastDimension = this.mc.world.getRegistryKey().getValue().toString();
        }
    }

    public void onDeactivate() {
        this.hudTracking = HudTracking.isEnabled(LootLensHud.class);
        if (!this.hudTracking) {
            this.clearAllState();
        }
    }

    private void clearAllState() {
        this.containers.clear();
        this.inventoryCheckedContainers.clear();
        this.scannedByScanner.clear();
        this.shulkerContainers.clear();
        this.checkedLootCounts.clear();
        this.lastOpenedContainer = null;
        this.lastInteractedContainer = null;
        this.inventoryReady = false;
        this.shulkerSummarySent = false;
        this.cleanupTimer = 0;
        this.autoOpener.clearTarget();
        this.autoCloseTimer = 0;
    }

    private boolean isAutoopenTarget(Block block) {
        StorageType type = this.classifyBlock(block);
        return type != null && type != StorageType.ENDER_CHEST;
    }

    private void markAutoOpened(BlockPos pos) {
        if (pos == null) return;
        BlockPos immutable = pos.toImmutable();
        this.autoOpener.markProcessed(immutable);
        BlockPos adjacent = this.findAdjacentChest(immutable, false);
        if (adjacent != null) this.autoOpener.markProcessed(adjacent);
    }

    private void tickAutoopen() {
        if (!this.isActive() || !((Boolean)this.autoopen.get()).booleanValue()) {
            this.autoOpener.clearTarget();
            this.autoCloseTimer = 0;
            return;
        }
        BlockPos target = this.autoOpener.getTargetContainer();
        if (target != null && this.mc.currentScreen instanceof GenericContainerScreen) {
            boolean ready = this.inventoryReady || ++this.autoCloseTimer >= 40;
            if (ready) {
                this.mc.player.closeHandledScreen();
                this.markAutoOpened(target);
                this.autoOpener.clearTarget();
                this.autoCloseTimer = 0;
                return;
            }
        } else if (target == null) {
            this.autoCloseTimer = 0;
        }
        if (this.mc.currentScreen != null && !(this.mc.currentScreen instanceof GenericContainerScreen)) {
            return;
        }
        this.autoOpener.tick(this.mc, (Integer)this.autoopenRange.get(), this::isAutoopenTarget, true);
    }

    @EventHandler
    private void onTickPre(TickEvent.Pre event) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        try {
            if (this.mc.world.getRegistryKey() == null) {
                return;
            }
        }
        catch (Exception e) {
            return;
        }
        if (this.dimensionChangeCooldown > 0) {
            --this.dimensionChangeCooldown;
            return;
        }
        try {
            String currDim = this.mc.world.getRegistryKey().getValue().toString();
            if (!currDim.equals(this.lastDimension)) {
                this.dimensionChangeCooldown = 40;
                this.lastDimension = currDim;
                this.autoOpener.reset();
                this.clearAllState();
                return;
            }
        }
        catch (Exception ignored) {
            return;
        }
        this.tickAutoopen();
        this.containers.entrySet().removeIf(entry -> {
            BlockPos pos = (BlockPos)entry.getKey();
            if (this.validateBlockType(this.mc.world.getBlockState(pos).getBlock(), (StorageType)((Object)((Object)entry.getValue())))) {
                return false;
            }
            this.inventoryCheckedContainers.remove(pos);
            this.scannedByScanner.remove(pos);
            this.shulkerContainers.remove(pos);
            this.checkedLootCounts.remove(pos);
            return true;
        });
        if (++this.cleanupTimer >= 40) {
            this.cleanupTimer = 0;
            this.cleanupDistantContainers();
        }
        BlockPos currentPos = this.mc.player.getBlockPos();
        this.scanBlockEntities(currentPos.getX() >> 4, currentPos.getZ() >> 4);
    }

    @EventHandler
    private void onTickPost(TickEvent.Post event) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        if (this.mc.currentScreen instanceof HandledScreen && !(this.mc.currentScreen instanceof InventoryScreen) && this.lastOpenedContainer != null && this.inventoryReady) {
            HandledScreen screen = (HandledScreen)this.mc.currentScreen;
            if (this.containers.containsKey(this.lastOpenedContainer) || this.shulkerContainers.contains(this.lastOpenedContainer) || this.inventoryCheckedContainers.contains(this.lastOpenedContainer)) {
                ArrayList<ItemStack> contents = new ArrayList<ItemStack>();
                for (Slot slot : screen.getScreenHandler().slots) {
                    contents.add(slot.getStack());
                }
                this.checkInventoryForShulkers(contents);
            }
        }
        if (this.mc.currentScreen == null && this.lastOpenedContainer != null) {
            this.lastOpenedContainer = null;
            this.inventoryReady = false;
            this.shulkerSummarySent = false;
        }
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (this.mc.currentScreen != null) {
            return;
        }
        Packet packet = event.packet;
        if (packet instanceof PlayerInteractBlockC2SPacket) {
            PlayerInteractBlockC2SPacket packet2 = (PlayerInteractBlockC2SPacket)packet;
            this.lastInteractedContainer = packet2.getBlockHitResult().getBlockPos().toImmutable();
            if (this.isActive() && ((Boolean)this.autoopen.get()).booleanValue()) {
                this.autoOpener.trackPlacedOnPacketSend(this.mc, packet2, this::isAutoopenTarget);
            }
        } else if (event.packet instanceof PlayerInteractEntityC2SPacket) {
            this.lastInteractedContainer = null;
        }
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        Packet packet = event.packet;
        if (!(packet instanceof InventoryS2CPacket)) {
            return;
        }
        InventoryS2CPacket packet2 = (InventoryS2CPacket)packet;
        this.mc.execute(() -> {
            HandledScreen screen;
            block7: {
                block6: {
                    if (!(this.isActive() || this.hudTracking && HudTracking.isEnabled(LootLensHud.class))) {
                        return;
                    }
                    Screen patt0$temp = this.mc.currentScreen;
                    if (!(patt0$temp instanceof HandledScreen)) break block6;
                    screen = (HandledScreen)patt0$temp;
                    if (this.lastOpenedContainer != null) break block7;
                }
                return;
            }
            ScreenHandler handler = screen.getScreenHandler();
            if (handler.syncId != MinecraftCompat.inventorySyncId(packet2)) {
                return;
            }
            List<ItemStack> items = MinecraftCompat.inventoryContents(packet2);
            if (items.size() < 36 || items.size() != handler.slots.size()) {
                GriefKit.LOG.warn("Loot Lens received an inventory with an unexpected number of slots.");
                return;
            }
            this.inventoryReady = true;
            this.checkInventoryForShulkers(items);
        });
    }

    @EventHandler
    private void onOpenScreen(OpenScreenEvent event) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        if (!(event.screen instanceof GenericContainerScreen)) {
            this.lastOpenedContainer = null;
            this.lastInteractedContainer = null;
            this.inventoryReady = false;
            return;
        }
        this.shulkerSummarySent = false;
        this.inventoryReady = false;
        if (this.lastInteractedContainer != null) {
            this.markAutoOpened(this.lastInteractedContainer);
        }
        this.lastOpenedContainer = this.lastInteractedContainer;
        this.lastInteractedContainer = null;
    }

    public void setLastInteractedPos(BlockPos pos) {
        this.lastInteractedContainer = pos;
    }

    private boolean isImmediateHighlight(StorageType type) {
        return switch (type.ordinal()) {
            default -> throw new MatchException(null, null);
            case 3, 4 -> true;
            case 0, 1, 2 -> false;
        };
    }

    private void refreshCheckedLoot() {
        for (Map.Entry<BlockPos, LootCounts> entry : this.checkedLootCounts.entrySet()) {
            int count;
            int n = count = (Boolean)this.ignoreEmptyShulkers.get() != false ? entry.getValue().nonEmpty() : entry.getValue().all();
            if (count > 0) {
                this.shulkerContainers.add(entry.getKey());
                continue;
            }
            this.shulkerContainers.remove(entry.getKey());
        }
    }

    private void checkInventoryForShulkers(List<ItemStack> items) {
        if (this.lastOpenedContainer == null || this.mc.world == null) {
            return;
        }
        StorageType type = this.classifyBlock(this.mc.world.getBlockState(this.lastOpenedContainer).getBlock());
        if (type == null || this.isImmediateHighlight(type)) {
            return;
        }
        this.containers.putIfAbsent(this.lastOpenedContainer, type);
        this.scannedByScanner.add(this.lastOpenedContainer);
        int playerInventoryStart = items.size() - 36;
        int shulkerCount = 0;
        int nonEmptyCount = 0;
        int customItemCount = 0;
        LinkedHashMap<String, Integer> contentsSummary = new LinkedHashMap<String, Integer>();
        boolean previouslyHad = this.shulkerContainers.contains(this.lastOpenedContainer);
        for (int i = 0; i < playerInventoryStart; ++i) {
            BlockItem bi;
            boolean isShulker;
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            Item item = stack.getItem();
            boolean bl = isShulker = item instanceof BlockItem && (bi = (BlockItem)item).getBlock() instanceof ShulkerBoxBlock;
            if (isShulker) {
                ++shulkerCount;
                ContainerComponent contents = (ContainerComponent)stack.get(DataComponentTypes.CONTAINER);
                if (contents == null) continue;
                boolean hasNonEmpty = false;
                for (ItemStack item2 : contents.iterateNonEmpty()) {
                    hasNonEmpty = true;
                    contentsSummary.merge(item2.getName().getString(), item2.getCount(), Integer::sum);
                }
                if (!hasNonEmpty) continue;
                ++nonEmptyCount;
                continue;
            }
            if (!((List)this.customItems.get()).contains(stack.getItem())) continue;
            ++customItemCount;
        }
        this.inventoryCheckedContainers.add(this.lastOpenedContainer);
        BlockPos adjacentChest = this.findAdjacentChest(this.lastOpenedContainer, false);
        if (adjacentChest != null) {
            this.inventoryCheckedContainers.add(adjacentChest);
        }
        if (adjacentChest == null && (type == StorageType.BARREL || playerInventoryStart != 54)) {
            shulkerCount += customItemCount;
            nonEmptyCount += customItemCount;
        }
        LootCounts counts = new LootCounts(shulkerCount, nonEmptyCount);
        this.checkedLootCounts.put(this.lastOpenedContainer, counts);
        if (adjacentChest != null) {
            this.checkedLootCounts.put(adjacentChest, counts);
        }
        int n = shulkerCount = (Boolean)this.ignoreEmptyShulkers.get() != false ? nonEmptyCount : shulkerCount;
        if (shulkerCount > 0) {
            this.shulkerContainers.add(this.lastOpenedContainer);
            if (adjacentChest != null) {
                this.shulkerContainers.add(adjacentChest);
            }
            if (!previouslyHad && this.isActive() && ((Boolean)this.notification.get()).booleanValue()) {
                this.mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
                this.info("%d %s found!", new Object[]{shulkerCount, shulkerCount == 1 ? "item" : "items"});
            }
        } else {
            this.shulkerContainers.remove(this.lastOpenedContainer);
            if (adjacentChest != null) {
                this.shulkerContainers.remove(adjacentChest);
            }
            if (previouslyHad && this.isActive() && ((Boolean)this.notification.get()).booleanValue()) {
                this.info("0 items found, removing highlight.", new Object[0]);
            }
        }
        if (!this.shulkerSummarySent && this.isActive() && ((Boolean)this.notification.get()).booleanValue() && !contentsSummary.isEmpty()) {
            ArrayList<String> entries = new ArrayList<String>();
            for (Map.Entry entry : contentsSummary.entrySet()) {
                if (entries.size() == 5) break;
                entries.add(String.valueOf(entry.getValue()) + "x " + (String)entry.getKey());
            }
            int remaining = contentsSummary.size() - entries.size();
            this.info("Shulker contents: %s%s", new Object[]{String.join((CharSequence)", ", entries), remaining > 0 ? " (+" + remaining + " more)" : ""});
            this.shulkerSummarySent = true;
        }
    }

    private void scanBlockEntities(int centerChunkX, int centerChunkZ) {
        int rangeBlocks = (Integer)this.range.get();
        int chunkRange = (rangeBlocks >> 4) + 1;
        int chunkRangeSq = chunkRange * chunkRange;
        int maxDistSq = rangeBlocks * rangeBlocks;
        BlockPos playerPos = this.mc.player.getBlockPos();
        for (int cx = centerChunkX - chunkRange; cx <= centerChunkX + chunkRange; ++cx) {
            for (int cz = centerChunkZ - chunkRange; cz <= centerChunkZ + chunkRange; ++cz) {
                WorldChunk chunk;
                int dx = cx - centerChunkX;
                int dz = cz - centerChunkZ;
                if (dx * dx + dz * dz > chunkRangeSq || (chunk = this.mc.world.getChunkManager().getChunk(cx, cz, ChunkStatus.FULL, false)) == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    Block block;
                    StorageType type;
                    BlockPos pos = be.getPos();
                    if (pos.getSquaredDistance((Vec3i)playerPos) > (double)maxDistSq || this.scannedByScanner.contains(pos) && !this.shulkerContainers.contains(pos) && !this.inventoryCheckedContainers.contains(pos) || (type = this.classifyBlock(block = this.mc.world.getBlockState(pos).getBlock())) == null) continue;
                    this.containers.put(pos, type);
                    this.scannedByScanner.add(pos);
                }
            }
        }
    }

    private StorageType classifyBlock(Block block) {
        if (block == Blocks.CHEST && ((Boolean)this.scanChests.get()).booleanValue()) {
            return StorageType.CHEST;
        }
        if (block == Blocks.TRAPPED_CHEST && ((Boolean)this.scanChests.get()).booleanValue()) {
            return StorageType.TRAPPED_CHEST;
        }
        if (block == Blocks.BARREL && ((Boolean)this.scanBarrels.get()).booleanValue()) {
            return StorageType.BARREL;
        }
        if (block == Blocks.ENDER_CHEST && ((Boolean)this.scanEnderChests.get()).booleanValue()) {
            return StorageType.ENDER_CHEST;
        }
        if (block instanceof ShulkerBoxBlock && ((Boolean)this.scanShulkerBoxes.get()).booleanValue()) {
            return StorageType.SHULKER_BOX;
        }
        return null;
    }

    private BlockPos findAdjacentChest(BlockPos pos, boolean checkContainers) {
        if (this.mc.world == null) {
            return null;
        }
        BlockState state = this.mc.world.getBlockState(pos);
        if (!(state.getBlock() instanceof ChestBlock)) {
            return null;
        }
        try {
            ChestType chestType = (ChestType)state.get((Property)ChestBlock.CHEST_TYPE);
            if (chestType == ChestType.SINGLE) {
                return null;
            }
            Direction facing = (Direction)state.get((Property)ChestBlock.FACING);
            Direction neighborDir = chestType == ChestType.LEFT ? facing.rotateYClockwise() : facing.rotateYCounterclockwise();
            BlockPos neighborPos = pos.offset(neighborDir);
            BlockState neighborState = this.mc.world.getBlockState(neighborPos);
            if (neighborState.getBlock() != state.getBlock()) {
                return null;
            }
            ChestType neighborType = (ChestType)neighborState.get((Property)ChestBlock.CHEST_TYPE);
            Direction neighborFacing = (Direction)neighborState.get((Property)ChestBlock.FACING);
            if (neighborFacing != facing || neighborType == ChestType.SINGLE || neighborType == chestType) {
                return null;
            }
            if (checkContainers && !this.containers.containsKey(neighborPos)) {
                return null;
            }
            return neighborPos;
        }
        catch (Exception ignored) {
            return null;
        }
    }

    private void removeContainersOfType(StorageType type) {
        this.containers.entrySet().removeIf(entry -> {
            if (entry.getValue() != type) {
                return false;
            }
            BlockPos pos = (BlockPos)entry.getKey();
            this.inventoryCheckedContainers.remove(pos);
            this.scannedByScanner.remove(pos);
            this.shulkerContainers.remove(pos);
            this.checkedLootCounts.remove(pos);
            return true;
        });
    }

    private void cleanupDistantContainers() {
        if (this.mc.player == null) {
            return;
        }
        BlockPos playerPos = this.mc.player.getBlockPos();
        int cleanupRange = (Integer)this.range.get() + ((Integer)this.range.get() >> 1);
        int cleanupRangeSq = cleanupRange * cleanupRange;
        this.containers.entrySet().removeIf(entry -> {
            if (((BlockPos)entry.getKey()).getSquaredDistance((Vec3i)playerPos) <= (double)cleanupRangeSq) {
                return false;
            }
            BlockPos pos = (BlockPos)entry.getKey();
            this.inventoryCheckedContainers.remove(pos);
            this.scannedByScanner.remove(pos);
            this.shulkerContainers.remove(pos);
            this.checkedLootCounts.remove(pos);
            return true;
        });
        this.checkedLootCounts.keySet().removeIf(pos -> pos.getSquaredDistance((Vec3i)playerPos) > (double)cleanupRangeSq);
        this.inventoryCheckedContainers.removeIf(pos -> pos.getSquaredDistance((Vec3i)playerPos) > (double)cleanupRangeSq);
        this.scannedByScanner.removeIf(pos -> pos.getSquaredDistance((Vec3i)playerPos) > (double)cleanupRangeSq);
        this.shulkerContainers.removeIf(pos -> pos.getSquaredDistance((Vec3i)playerPos) > (double)cleanupRangeSq);
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        boolean isSpectral = this.renderMode.get() == RenderMode.SPECTRAL;
        boolean isPulse = this.renderMode.get() == RenderMode.PULSE;
        HashSet<BlockPos> toRemove = new HashSet<BlockPos>();
        HashSet<BlockPos> renderedDoubleChests = new HashSet<BlockPos>();
        ArrayList<BeamData> beamsToRender = new ArrayList<BeamData>();
        for (Map.Entry<BlockPos, StorageType> entry : this.containers.entrySet()) {
            boolean shouldBeam;
            SettingColor baseColor;
            Box renderBox;
            BlockPos pos = entry.getKey();
            StorageType type = entry.getValue();
            boolean shouldRender = this.isImmediateHighlight(type) || this.shulkerContainers.contains(pos);
            if (!shouldRender || renderedDoubleChests.contains(pos)) continue;
            BlockState currentState = this.mc.world.getBlockState(pos);
            if (!this.validateBlockType(currentState.getBlock(), type)) {
                toRemove.add(pos);
                continue;
            }
            BlockPos adjacentPos = this.findAdjacentChest(pos, true);
            if (adjacentPos != null) {
                renderBox = this.createPaddedDoubleChestBox(pos, adjacentPos);
                renderedDoubleChests.add(adjacentPos);
            } else {
                renderBox = type == StorageType.SHULKER_BOX ? this.createShulkerBox(pos, currentState) : this.createPaddedBox(pos);
            }
            SettingColor settingColor = baseColor = this.isImmediateHighlight(type) ? this.getColor(type) : (SettingColor)this.shulkerFoundColor.get();
            if (isSpectral) {
                int fillAlpha = (Integer)this.spectralFillAlpha.get();
                int lineAlpha = (Boolean)this.spectralOutline.get() == false ? 0 : baseColor.a;
                event.renderer.box(renderBox, (Color)this.withAlpha(baseColor, fillAlpha), (Color)this.withAlpha(baseColor, lineAlpha), (Boolean)this.spectralOutline.get() != false ? ShapeMode.Both : ShapeMode.Sides, 0);
            } else if (isPulse) {
                this.renderPulseBox(event, renderBox, baseColor);
            } else {
                this.renderGlowLayers(event, renderBox, baseColor);
                event.renderer.box(renderBox, (Color)this.withAlpha(baseColor, 0), (Color)baseColor, ShapeMode.Lines, 0);
            }
            if (!(shouldBeam = type != StorageType.ENDER_CHEST)) continue;
            SettingColor beamColor = isPulse && (Boolean)this.pulseBeams.get() != false ? this.pulseColor(baseColor) : baseColor;
            beamsToRender.add(new BeamData(renderBox, beamColor));
        }
        this.renderBeams(event, beamsToRender);
        if (!toRemove.isEmpty()) {
            for (BlockPos removePos : toRemove) {
                this.containers.remove(removePos);
                this.inventoryCheckedContainers.remove(removePos);
                this.scannedByScanner.remove(removePos);
                this.shulkerContainers.remove(removePos);
                this.checkedLootCounts.remove(removePos);
            }
        }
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

    private SettingColor withAlpha(SettingColor color, int alpha) {
        return new SettingColor(color.r, color.g, color.b, Math.min(255, Math.max(0, alpha)));
    }

    private Box createPaddedBox(BlockPos pos) {
        double p = 0.0625;
        return new Box((double)pos.getX() + p, (double)pos.getY() + p, (double)pos.getZ() + p, (double)(pos.getX() + 1) - p, (double)(pos.getY() + 1) - p, (double)(pos.getZ() + 1) - p);
    }

    private Box createShulkerBox(BlockPos pos, BlockState state) {
        try {
            Box shape = state.getOutlineShape((BlockView)this.mc.world, pos).getBoundingBox();
            double p = 0.03125;
            return new Box((double)pos.getX() + shape.minX - p, (double)pos.getY() + shape.minY - p, (double)pos.getZ() + shape.minZ - p, (double)pos.getX() + shape.maxX + p, (double)pos.getY() + shape.maxY + p, (double)pos.getZ() + shape.maxZ + p);
        }
        catch (Exception ignored) {
            return this.createPaddedBox(pos);
        }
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

    private boolean validateBlockType(Block block, StorageType type) {
        return switch (type.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (block == Blocks.CHEST) {
                    yield true;
                }
                yield false;
            }
            case 1 -> {
                if (block == Blocks.TRAPPED_CHEST) {
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                if (block == Blocks.BARREL) {
                    yield true;
                }
                yield false;
            }
            case 3 -> block instanceof ShulkerBoxBlock;
            case 4 -> block == Blocks.ENDER_CHEST;
        };
    }

    private SettingColor getColor(StorageType type) {
        return switch (type.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0, 1 -> (SettingColor)this.chestColor.get();
            case 2 -> (SettingColor)this.barrelColor.get();
            case 3 -> (SettingColor)this.shulkerBoxColor.get();
            case 4 -> (SettingColor)this.enderChestColor.get();
        };
    }

    public int getTotalContainers() {
        return this.containers.size();
    }

    public int getDoubleChestCount() {
        if (this.mc.world == null) {
            return 0;
        }
        HashSet<BlockPos> counted = new HashSet<BlockPos>();
        int count = 0;
        for (Map.Entry<BlockPos, StorageType> entry : this.containers.entrySet()) {
            BlockState state;
            BlockPos pos = entry.getKey();
            StorageType type = entry.getValue();
            if (type != StorageType.CHEST && type != StorageType.TRAPPED_CHEST || counted.contains(pos) || !((state = this.mc.world.getBlockState(pos)).getBlock() instanceof ChestBlock)) continue;
            try {
                BlockPos adjacent;
                ChestType chestType = (ChestType)state.get((Property)ChestBlock.CHEST_TYPE);
                if (chestType == ChestType.SINGLE || (adjacent = this.findAdjacentChest(pos, false)) == null) continue;
                counted.add(pos);
                counted.add(adjacent);
                if ((this.inventoryCheckedContainers.contains(pos) || this.inventoryCheckedContainers.contains(adjacent)) && !this.shulkerContainers.contains(pos) && !this.shulkerContainers.contains(adjacent)) continue;
                ++count;
            }
            catch (Exception exception) {}
        }
        return count;
    }

    public int getShulkerBoxCount() {
        int count = 0;
        for (StorageType type : this.containers.values()) {
            if (type != StorageType.SHULKER_BOX) continue;
            ++count;
        }
        return count;
    }

    public int getEnderChestCount() {
        int count = 0;
        for (StorageType type : this.containers.values()) {
            if (type != StorageType.ENDER_CHEST) continue;
            ++count;
        }
        return count;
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

    private class HudTracker {
        private HudTracker() {
        }

        @EventHandler
        private void onTick(TickEvent.Pre event) {
            if (LootLens.this.isActive()) {
                return;
            }
            boolean enabled = HudTracking.isEnabled(LootLensHud.class);
            if (!enabled) {
                if (LootLens.this.hudTracking) {
                    LootLens.this.clearAllState();
                }
                LootLens.this.hudTracking = false;
                return;
            }
            if (((LootLens)LootLens.this).mc.player == null || ((LootLens)LootLens.this).mc.world == null) {
                return;
            }
            if (!LootLens.this.hudTracking) {
                LootLens.this.startTracking();
                LootLens.this.hudTracking = true;
            }
            LootLens.this.onTickPre(event);
        }

        @EventHandler
        private void onTickPost(TickEvent.Post event) {
            if (!LootLens.this.isActive() && LootLens.this.hudTracking && HudTracking.isEnabled(LootLensHud.class)) {
                LootLens.this.onTickPost(event);
            }
        }

        @EventHandler
        private void onOpenScreen(OpenScreenEvent event) {
            if (!LootLens.this.isActive() && LootLens.this.hudTracking && HudTracking.isEnabled(LootLensHud.class)) {
                LootLens.this.onOpenScreen(event);
            }
        }

        @EventHandler
        private void onPacketSend(PacketEvent.Send event) {
            if (!LootLens.this.isActive() && LootLens.this.hudTracking && HudTracking.isEnabled(LootLensHud.class)) {
                LootLens.this.onPacketSend(event);
            }
        }

        @EventHandler
        private void onPacketReceive(PacketEvent.Receive event) {
            if (!LootLens.this.isActive()) {
                LootLens.this.onPacketReceive(event);
            }
        }

        @EventHandler
        private void onGameJoined(GameJoinedEvent event) {
            if (LootLens.this.isActive() || HudTracking.isEnabled(LootLensHud.class)) {
                LootLens.this.startTracking();
                LootLens.this.hudTracking = !LootLens.this.isActive();
            }
        }

        @EventHandler
        private void onGameLeft(GameLeftEvent event) {
            LootLens.this.autoOpener.reset();
            LootLens.this.clearAllState();
            LootLens.this.hudTracking = false;
        }
    }

    private static enum StorageType {
        CHEST,
        TRAPPED_CHEST,
        BARREL,
        SHULKER_BOX,
        ENDER_CHEST;

    }

    private record LootCounts(int all, int nonEmpty) {
    }

    private record BeamData(Box box, SettingColor color) {
    }
}

