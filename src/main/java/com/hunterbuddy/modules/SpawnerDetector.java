package com.hunterbuddy.modules;

import com.hunterbuddy.HunterBuddyAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.BlockUpdateEvent;
import meteordevelopment.meteorclient.events.world.ChunkDataEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.RenderUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SpawnerDetector (AutoFarm 除外版):
 * 周辺のスポナーを検知し、ESP・トレーサー・サウンド・チャット通知を行います。
 * SpawnerRunHud の表示に必要なステータス情報も提供します。
 */
public class SpawnerDetector extends Module {
    private static final SoundEvent SPAWNER_FOUND_SOUND = SoundEvent.of(Identifier.of("hunterbuddy", "spawner_found"));

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    private final Setting<Boolean> chatAlert = sgGeneral.add(new BoolSetting.Builder()
        .name("chat-alert")
        .description("スポナーを発見した時にチャットへ通知します。")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> playSound = sgGeneral.add(new BoolSetting.Builder()
        .name("play-sound")
        .description("スポナーを発見した時に効果音を再生します。")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> scanIntervalTicks = sgGeneral.add(new IntSetting.Builder()
        .name("scan-interval")
        .description("チャンク内のスポナーを再スキャンする間隔 (tick)。")
        .defaultValue(20)
        .range(5, 100)
        .sliderRange(5, 100)
        .build()
    );

    private final Setting<Boolean> render = sgRender.add(new BoolSetting.Builder()
        .name("render")
        .description("検知したスポナーをハイライト表示します。")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> tracers = sgRender.add(new BoolSetting.Builder()
        .name("tracers")
        .description("検知したスポナーへトレーサー線を描画します。")
        .defaultValue(true)
        .visible(render::get)
        .build()
    );

    private final Setting<ShapeMode> shapeMode = sgRender.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("ボックスの描画モード。")
        .defaultValue(ShapeMode.Both)
        .visible(render::get)
        .build()
    );

    private final Setting<SettingColor> sideColor = sgRender.add(new ColorSetting.Builder()
        .name("side-color")
        .description("面の描画色。")
        .defaultValue(new SettingColor(255, 170, 0, 50))
        .visible(render::get)
        .build()
    );

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .description("枠線・トレーサーの描画色。")
        .defaultValue(new SettingColor(255, 170, 0, 220))
        .visible(render::get)
        .build()
    );

    private final Set<BlockPos> spawners = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Set<BlockPos> notifiedSpawners = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private int scanTimer = 0;

    private int statRoomsFarmed = 0;
    private int statSpawnersBroken = 0;
    private int statChestsBroken = 0;
    private int statShulkersFound = 0;

    public SpawnerDetector() {
        super(HunterBuddyAddon.VISUALS_CATEGORY, "spawner-detector", "周辺のスポナーを検知してESP・通知を行います（AutoFarm除外版）。");
    }

    @Override
    public void onActivate() {
        spawners.clear();
        notifiedSpawners.clear();
        scanTimer = 0;
        scanLoadedChunks();
    }

    @Override
    public void onDeactivate() {
        spawners.clear();
        notifiedSpawners.clear();
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.world == null || mc.player == null) return;
        if (scanTimer++ >= scanIntervalTicks.get()) {
            scanTimer = 0;
            scanLoadedChunks();
        }
        spawners.removeIf(pos -> {
            if (mc.world.getBlockState(pos).getBlock() == Blocks.SPAWNER) return false;
            notifiedSpawners.remove(pos);
            statSpawnersBroken++;
            return true;
        });
    }

    @EventHandler
    private void onChunkData(ChunkDataEvent event) {
        scanChunk(event.chunk());
    }

    @EventHandler
    private void onBlockUpdate(BlockUpdateEvent event) {
        BlockPos pos = event.pos;
        if (event.newState.isOf(Blocks.SPAWNER)) {
            onSpawnerFound(pos);
        } else {
            if (spawners.remove(pos)) {
                notifiedSpawners.remove(pos);
            }
        }
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (!render.get() || spawners.isEmpty()) return;
        for (BlockPos pos : spawners) {
            event.renderer.box(pos, sideColor.get(), lineColor.get(), shapeMode.get(), 0);
            if (tracers.get()) {
                event.renderer.line(RenderUtils.center.x, RenderUtils.center.y, RenderUtils.center.z,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, lineColor.get());
            }
        }
    }

    private void scanLoadedChunks() {
        if (mc.world == null || mc.player == null) return;
        int viewDist = mc.options.getViewDistance().getValue();
        BlockPos p = mc.player.getBlockPos();
        int cx = p.getX() >> 4;
        int cz = p.getZ() >> 4;
        for (int dx = -viewDist; dx <= viewDist; dx++) {
            for (int dz = -viewDist; dz <= viewDist; dz++) {
                WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(cx + dx, cz + dz, false);
                if (chunk != null) scanChunk(chunk);
            }
        }
    }

    private void scanChunk(WorldChunk chunk) {
        if (chunk == null) return;
        for (BlockEntity be : chunk.getBlockEntities().values()) {
            if (be instanceof MobSpawnerBlockEntity) {
                onSpawnerFound(be.getPos());
            }
        }
    }

    private void onSpawnerFound(BlockPos pos) {
        BlockPos immutable = pos.toImmutable();
        boolean isNew = spawners.add(immutable);
        if (notifiedSpawners.add(immutable)) {
            if (chatAlert.get()) {
                info("Spawner found at " + immutable.toShortString());
            }
            if (playSound.get() && mc.world != null && mc.player != null) {
                mc.world.playSound(mc.player, immutable, SPAWNER_FOUND_SOUND, SoundCategory.BLOCKS, 1.0f, 1.0f);
            }
        } else if (!isNew) {
            // already known
        }
    }

    // --- HUD compatibility API (AutoFarm removed; kept so SpawnerRunHud compiles) ---
    public static final class Site {
        public final BlockPos center;
        public final Room room;
        public final String mob;
        public Site(BlockPos center, Room room, String mob) {
            this.center = center;
            this.room = room;
            this.mob = mob;
        }
    }

    public record Room(int cx, int cy, int cz, int k, int p,
                       int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
                       boolean modern, double fit) {}

    public boolean isBusyFarming() { return false; }
    public Site getAutoSite() { return null; }
    public String getAutoStateName() { return "IDLE"; }
    public boolean isAutoPaused() { return false; }
    public String getAutoPauseReason() { return ""; }
    public boolean isAutoSoloTransitOnly() { return false; }
    public BlockPos getAutoWalkTarget() { return null; }
    public BlockPos getAutoShaftPos() { return null; }
    public BlockPos getAutoColumnExitPos() { return null; }
    public Integer getAutoColumnMinY() { return null; }
    public Integer getAutoColumnMaxY() { return null; }
    public int getAutoSideDigTries() { return 0; }
    public int getAutoSideDigMaxTries() { return 0; }
    public int getAutoTakeoffRetries() { return 0; }
    public int getAutoMaxTakeoffRetries() { return 0; }
    public int getAutoReachTries() { return 0; }
    public int getAutoMaxReachTries() { return 0; }
    public int getAutoRoomCurrentIndex() { return 0; }
    public int getAutoRoomTotal() { return 0; }

    public int getStatRoomsFarmed() { return statRoomsFarmed; }
    public int getStatSpawnersBroken() { return statSpawnersBroken; }
    public int getStatChestsBroken() { return statChestsBroken; }
    public int getStatShulkersFound() { return statShulkersFound; }
    public int getKnownSpawnerCount() { return spawners.size(); }
    public void addStatShulkersFound(int n) { statShulkersFound += Math.max(0, n); }
    public void clearSpawners() { spawners.clear(); notifiedSpawners.clear(); }
    public String formatKnownSpawners() { return spawners.size() + " known"; }
}
