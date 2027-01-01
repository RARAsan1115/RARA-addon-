package com.griefkit.modules;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.griefkit.helpers.HotbarSupply;
import com.griefkit.helpers.gooner.BaritoneInterface;
import com.griefkit.helpers.gooner.BaritoneState;
import com.griefkit.helpers.gooner.GoonerPlacement;
import com.griefkit.helpers.gooner.HighwayDetector;
import com.griefkit.helpers.gooner.SetbackMonitor;
import com.griefkit.helpers.gooner.HighwayDetector.HighwayAxis;
import com.griefkit.managers.ToolManager;
import com.griefkit.helpers.gooner.HighwayDetector.HighwayInfo;
import com.griefkit.helpers.gooner.StatsHandler;

import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.gui.widgets.containers.WVerticalList;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BlockListSetting;
import meteordevelopment.meteorclient.settings.BlockSetting;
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
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

public class HighwayGrief extends Module {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final long BARITONE_RECHECK_MS = 3000L;

    public enum Mode {
        Ebounce("Ebounce"),
        HighwayClogger("highway Clogger");

        private final String label;

        Mode(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    // ── Setting Groups ─────────────────────────────────────────────────────────
    private final SettingGroup sgGeneral   = settings.getDefaultGroup();
    private final SettingGroup sgEbounce  = settings.createGroup("Ebounce");
    private final SettingGroup sgEbounceSupply = settings.createGroup("Supply");
    private final SettingGroup sgEbounceIntegration = settings.createGroup("Integration");
    private final SettingGroup sgHighway   = settings.createGroup("Highway Clogger");
    private final SettingGroup sgDetection = settings.createGroup("Detection");
    private final SettingGroup sgRender    = settings.createGroup("Render");
    private final SettingGroup sgPattern1 = settings.createGroup("Pattern 1");
    private final SettingGroup sgPattern2 = settings.createGroup("Pattern 2");
    private final SettingGroup sgPattern3 = settings.createGroup("Pattern 3");
    private final SettingGroup sgPattern4 = settings.createGroup("Pattern 4");
    private final SettingGroup sgPattern5 = settings.createGroup("Pattern 5");
    private final SettingGroup sgPattern6 = settings.createGroup("Pattern 6");

    // ── Mode ───────────────────────────────────────────────────────────────────
    private final Setting<Mode> mode = sgGeneral.add(new EnumSetting.Builder<Mode>()
        .name("mode")
        .description("Ebounce clogger or highway Clogger.")
        .defaultValue(Mode.Ebounce)
        .onChanged(m -> onModeChanged())
        .build());

    // ── Ebounce settings ───────────────────────────────────────────────────────
    private final Setting<Block> ebBlock = sgEbounce.add(new BlockSetting.Builder()
        .name("block")
        .description("Block to place for clogging.")
        .defaultValue(Blocks.OBSIDIAN)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Integer> ebBackMin = sgEbounce.add(new IntSetting.Builder()
        .name("back-min")
        .description("Minimum blocks behind player to place.")
        .defaultValue(2)
        .min(1).max(16)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Integer> ebBackMax = sgEbounce.add(new IntSetting.Builder()
        .name("back-max")
        .description("Maximum blocks behind player to place.")
        .defaultValue(6)
        .min(1).max(32)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Integer> ebHalfWidth = sgEbounce.add(new IntSetting.Builder()
        .name("half-width")
        .description("Horizontal half-width of the clog box (left/right). 2 => width 5.")
        .defaultValue(2)
        .min(0).max(8)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Integer> ebHeight = sgEbounce.add(new IntSetting.Builder()
        .name("height")
        .description("Vertical range (0..height-1) above the base Y.")
        .defaultValue(3)
        .min(1).max(6)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Integer> ebPlacementsPerMove = sgEbounce.add(new IntSetting.Builder()
        .name("placements-per-move")
        .description("How many placements to schedule each time you move enough.")
        .defaultValue(6)
        .min(1).max(20)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Double> ebMoveThreshold = sgEbounce.add(new DoubleSetting.Builder()
        .name("move-threshold")
        .description("Distance (blocks) you must move before scheduling more placements.")
        .defaultValue(2.5)
        .min(0.05).max(10.0)
        .sliderRange(0.05, 5.0)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Integer> ebPlaceDelay = sgEbounce.add(new IntSetting.Builder()
        .name("place-delay")
        .description("Minimum delay in milliseconds between block placements (max one placement per tick).")
        .defaultValue(40)
        .min(0).max(500)
        .sliderRange(0, 250)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Double> ebChance = sgEbounce.add(new DoubleSetting.Builder()
        .name("chance")
        .description("Chance per scheduled attempt to actually enqueue (adds randomness).")
        .defaultValue(1.0)
        .min(0.0).max(1.0)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Boolean> ebRequireReplaceableNow = sgEbounce.add(new BoolSetting.Builder()
        .name("require-replaceable-now")
        .description("Only enqueue if the world is currently replaceable at the target.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Boolean> ebAutoReplenish = sgEbounceSupply.add(new BoolSetting.Builder()
        .name("auto-replenish")
        .description("Automatically refill the selected block from inventory.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Integer> ebReplenishThreshold = sgEbounceSupply.add(new IntSetting.Builder()
        .name("replenish-threshold")
        .description("Refill hotbar when block count falls below this value.")
        .defaultValue(32)
        .min(1).max(64)
        .sliderMax(64)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Boolean> ebLowInventoryWarning = sgEbounceSupply.add(new BoolSetting.Builder()
        .name("low-inventory-warning")
        .description("Warn when total block count falls below threshold + 64.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    private final Setting<Boolean> ebHuntAddonIntegration = sgEbounceIntegration.add(new BoolSetting.Builder()
        .name("hunt-addon-integration")
        .description("Auto-disable Hunt addon modules when clogger stops placing.")
        .defaultValue(false)
        .visible(() -> mode.get() == Mode.Ebounce)
        .build());

    // ── General ────────────────────────────────────────────────────────────────
    private final Setting<Boolean> usePattern2 = sgHighway.add(new BoolSetting.Builder()
        .name("use-pattern-2")
        .description("Include pattern 2 in the build cycle.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> usePattern3 = sgHighway.add(new BoolSetting.Builder()
        .name("use-pattern-3")
        .description("Include pattern 3 in the build cycle.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> usePattern4 = sgHighway.add(new BoolSetting.Builder()
        .name("use-pattern-4")
        .description("Include pattern 4 in the build cycle.")
        .defaultValue(false)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> usePattern5 = sgHighway.add(new BoolSetting.Builder()
        .name("use-pattern-5")
        .description("Include pattern 5 in the build cycle.")
        .defaultValue(false)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> usePattern6 = sgHighway.add(new BoolSetting.Builder()
        .name("use-pattern-6")
        .description("Include pattern 6 in the build cycle.")
        .defaultValue(false)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Integer> placeDelay = sgHighway.add(new IntSetting.Builder()
        .name("place-delay-ms")
        .description("Milliseconds between individual block placements.")
        .defaultValue(30)
        .min(0)
        .sliderMax(500)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Integer> patternDelay = sgHighway.add(new IntSetting.Builder()
        .name("pattern-delay-ticks")
        .description("Ticks to wait between pattern cycles.")
        .defaultValue(2)
        .min(1)
        .sliderMax(100)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> savePatterns = sgHighway.add(new BoolSetting.Builder()
        .name("save-patterns")
        .description("Save and reload wall patterns from config/GriefKit/highway_clogger_patterns.json.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> autoWalk = sgHighway.add(new BoolSetting.Builder()
        .name("auto-walk")
        .description("Use Baritone to walk backward one step after each completed pattern.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> patchHolesBeforeWalk = sgHighway.add(new BoolSetting.Builder()
        .name("patch-holes-before-walk")
        .description("Place a bridge block under the next walk destination when standing over a gap.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HighwayClogger && autoWalk.get())
        .build());

    private final Setting<List<Block>> holePatchIgnoreBlocks = sgHighway.add(new BlockListSetting.Builder()
        .name("hole-patch-ignore-blocks")
        .description("Blocks already present below the walk destination that should not be replaced when patching holes.")
        .defaultValue(List.of(
            Blocks.SOUL_SAND, Blocks.SOUL_SOIL,
            Blocks.WITHER_SKELETON_SKULL, Blocks.WITHER_SKELETON_WALL_SKULL))
        .visible(() -> mode.get() == Mode.HighwayClogger && autoWalk.get() && patchHolesBeforeWalk.get())
        .build());

    private final Setting<Integer> autoWalkDelay = sgHighway.add(new IntSetting.Builder()
        .name("auto-walk-delay-ms")
        .description("Extra milliseconds to wait after a pattern finishes before invoking Baritone.")
        .defaultValue(0)
        .min(0)
        .sliderMax(5000)
        .visible(() -> mode.get() == Mode.HighwayClogger && autoWalk.get())
        .build());

    private final Setting<Integer> refillThreshold = sgHighway.add(new IntSetting.Builder()
        .name("refill-threshold")
        .description("Pull a fresh stack from inventory when the hotbar placement slot drops below this count.")
        .defaultValue(32)
        .min(1)
        .max(64)
        .sliderMax(64)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Integer> placeHotbarSlot = sgHighway.add(new IntSetting.Builder()
        .name("place-hotbar-slot")
        .description("Preferred hotbar slot (1–9) for block placement.")
        .defaultValue(1)
        .min(1)
        .max(9)
        .sliderMax(9)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> suppressBaritoneChat = sgHighway.add(new BoolSetting.Builder()
        .name("suppress-baritone-chat")
        .description("Suppress Baritone chat spam during auto-walk.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HighwayClogger && autoWalk.get())
        .build());

    private final Setting<Boolean> diagonalBuilding = sgHighway.add(new BoolSetting.Builder()
        .name("diagonal-building-override")
        .description("Force diagonal building even when highway detection says straight. Has no effect if detection is enabled and succeeds.")
        .defaultValue(false)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> autoMineEchests = sgHighway.add(new BoolSetting.Builder()
        .name("auto-mine-echests")
        .description("Automatically mine ender chests found in the highway lane or in a pattern cell.")
        .defaultValue(false)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Integer> mineScanDistance = sgHighway.add(new IntSetting.Builder()
        .name("mine-scan-distance")
        .description("Blocks ahead to scan for ender chests in the walk lane when auto-mine-echests is enabled.")
        .defaultValue(5)
        .min(1)
        .max(12)
        .sliderMax(12)
        .visible(() -> mode.get() == Mode.HighwayClogger && autoMineEchests.get())
        .build());

    // ── Detection ─────────────────────────────────────────────────────────────
    private final Setting<Double> detectionConfidence = sgDetection.add(new DoubleSetting.Builder()
        .name("min-confidence")
        .description("Minimum detection confidence (0.1–1.0). Lower = more permissive.")
        .defaultValue(0.3)
        .range(0.1, 1.0)
        .sliderRange(0.1, 1.0)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> detectRingRoads = sgDetection.add(new BoolSetting.Builder()
        .name("detect-ring-roads")
        .description("Classify ring roads (axis-aligned squares at known distances from 0,0).")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> detectDiamondRoads = sgDetection.add(new BoolSetting.Builder()
        .name("detect-diamond-roads")
        .description("Classify diamond roads (45° rotated squares at known |x|+|z| distances).")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Keybind> rescanKey = sgDetection.add(new KeybindSetting.Builder()
        .name("rescan-key")
        .description("Press to re-detect the highway at your current position without disabling the module.")
        .defaultValue(Keybind.none())
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Boolean> legitRotation = sgHighway.add(new BoolSetting.Builder()
        .name("legit-rotation")
        .description("Rotate client-side to face each placement target before sending the packet.")
        .defaultValue(false)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    // ── Render ─────────────────────────────────────────────────────────────────
    private final Setting<Boolean> renderOverlay = sgRender.add(new BoolSetting.Builder()
        .name("render-overlay")
        .description("Show a 3-D box overlay of the current wall pattern.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<RenderMode> renderMode = sgRender.add(new EnumSetting.Builder<RenderMode>()
        .name("render-mode")
        .description("RedGreen: placed = green, pending = red.  Custom: use the colors below.")
        .defaultValue(RenderMode.RedGreen)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<ShapeMode> shapeMode = sgRender.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .defaultValue(ShapeMode.Both)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<SettingColor> sideColor = sgRender.add(new ColorSetting.Builder()
        .name("side-color")
        .defaultValue(new SettingColor(255, 255, 255, 50))
        .visible(() -> mode.get() == Mode.HighwayClogger && renderMode.get() == RenderMode.Custom)
        .build());

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .defaultValue(new SettingColor(255, 255, 255, 255))
        .visible(() -> mode.get() == Mode.HighwayClogger && renderMode.get() == RenderMode.Custom)
        .build());

    // ── Per-pattern block types ─────────────────────────────────────────────
    private final Setting<Block> pattern1BlockType = sgPattern1.add(new BlockSetting.Builder()
        .name("block-type")
        .description("Block placed for pattern 1.")
        .defaultValue(Blocks.OBSIDIAN)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Block> pattern2BlockType = sgPattern2.add(new BlockSetting.Builder()
        .name("block-type")
        .description("Block placed for pattern 2.")
        .defaultValue(Blocks.CRYING_OBSIDIAN)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Block> pattern3BlockType = sgPattern3.add(new BlockSetting.Builder()
        .name("block-type")
        .description("Block placed for pattern 3.")
        .defaultValue(Blocks.OBSIDIAN)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Block> pattern4BlockType = sgPattern4.add(new BlockSetting.Builder()
        .name("block-type")
        .description("Block placed for pattern 4.")
        .defaultValue(Blocks.CRYING_OBSIDIAN)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Block> pattern5BlockType = sgPattern5.add(new BlockSetting.Builder()
        .name("block-type")
        .description("Block placed for pattern 5.")
        .defaultValue(Blocks.OBSIDIAN)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    private final Setting<Block> pattern6BlockType = sgPattern6.add(new BlockSetting.Builder()
        .name("block-type")
        .description("Block placed for pattern 6.")
        .defaultValue(Blocks.CRYING_OBSIDIAN)
        .visible(() -> mode.get() == Mode.HighwayClogger)
        .build());

    // ── Enums ──────────────────────────────────────────────────────────────────
    private enum RenderMode { RedGreen, Custom }

    private enum State {
        BUILDING, PATTERN_COMPLETE_DELAY, WALKING, WAITING
    }

    // ── 5×7 grid patterns [row 0..4][col 0..6] ─────────────────────────────────
    private boolean[][] pattern1 = new boolean[5][7];
    private boolean[][] pattern2 = new boolean[5][7];
    private boolean[][] pattern3 = new boolean[5][7];
    private boolean[][] pattern4 = new boolean[5][7];
    private boolean[][] pattern5 = new boolean[5][7];
    private boolean[][] pattern6 = new boolean[5][7];

    // ── Runtime state ──────────────────────────────────────────────────────────
    private int     currentPatternIndex = 1;
    private int     buildStep           = 0;
    private State   state               = State.BUILDING;
    private long    lastPlaceTime       = 0;
    private long    patternCompleteTime = 0;
    private int     walkTicks           = 0;
    private final List<BlockPos> placedBlocks = new ArrayList<>();
    private Direction initialFacing;

    // ── Detection state ────────────────────────────────────────────────────────
    private HighwayInfo detectedHighway  = null;
    private HighwayAxis detectedAxis     = null;
    private boolean     detectedDiagonal = false;

    // ── Ebounce runtime state ──────────────────────────────────────────────────
    private static final double EB_REACH = 4.5;
    private static final int EB_MAX_PENDING = 64;
    private final Random ebRng = new Random();
    private final Deque<BlockPos> ebPendingTargets = new ArrayDeque<>();
    private Vec3d ebLastPos = null;
    private long ebLastPlaceMs = 0L;
    private boolean ebHasWarnedLowInventory = false;
    private boolean ebHuntAddonDetected = false;
    private boolean ebElytraFlyWasEnabled = false;
    private boolean ebFreeLookWasEnabled = false;

    // Delayed Baritone step — 1-tick wait after a hole-patch block is placed
    private boolean   pendingBaritone     = false;
    private int       pendingBaritoneTicks = 0;
    private Direction pendingFacing;
    private boolean   pendingDiagonal;
    private int       pendingBlocks;

    // Hotbar
    private int pinnedHotbarSlotRuntime = -1;

    // Echest mining state (auto-mine-echests)
    private BlockPos miningEchestPos = null;

    // Baritone availability (throttled)
    private boolean baritoneAvailable  = false;
    private boolean baritoneWarned     = false;
    private long    lastBaritoneCheckMs = 0L;

    // ── JSON pattern persistence ───────────────────────────────────────────────
    private static final Gson   GSON         = new GsonBuilder().setPrettyPrinting().create();
    private static final String PATTERN_FILE = "highway_clogger_patterns.json";
    private static boolean patternsLoadedOnce = false;

    private static class PatternConfig {
        public boolean[][] pattern1;
        public boolean[][] pattern2;
        public boolean[][] pattern3;
        public boolean[][] pattern4;
        public boolean[][] pattern5;
        public boolean[][] pattern6;
    }

    // ── Constructor ────────────────────────────────────────────────────────────
    public HighwayGrief() {
        super(Categories.World, "highwayGrief",
            "Highway griefing toolkit: randomly clogs behind you while flying (Ebounce) or builds " +
            "user-configurable 5×7 wall patterns with auto-walk (highway Clogger).");

        for (int i = 0; i < 5; i++) {
            Arrays.fill(pattern1[i], false);
            Arrays.fill(pattern2[i], false);
            Arrays.fill(pattern3[i], false);
            Arrays.fill(pattern4[i], false);
            Arrays.fill(pattern5[i], false);
            Arrays.fill(pattern6[i], false);
        }

        loadPatternsFromFile();
    }

    // ── GUI: per-pattern checkbox grids ───────────────────────────────────────
    @Override
    public WWidget getWidget(GuiTheme theme) {
        WVerticalList list = theme.verticalList();
        if (mode.get() != Mode.HighwayClogger) {
            list.add(theme.label("Ebounce mode uses the Ebounce, Supply and Integration settings."));
            return list;
        }

        for (int n = 1; n <= 6; n++) {
            list.add(theme.label("Pattern " + n + (isPatternEnabled(n) ? "" : " (disabled)"))).expandX();
            WTable table = theme.table();
            list.add(table);

            boolean[][] pat = getPatternByIndex(n);
            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 7; col++) {
                    final int r = row, c = col;
                    var box = table.add(theme.checkbox(pat[r][c])).widget();
                    box.action = () -> pat[r][c] = box.checked;
                }
                table.row();
            }
        }

        return list;
    }

    // ── Pattern persistence ────────────────────────────────────────────────────
    private File getPatternFile() {
        File dir = new File(MinecraftClient.getInstance().runDirectory, "config/GriefKit");
        if (!dir.exists()) //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        return new File(dir, PATTERN_FILE);
    }

    private void loadPatternsFromFile() {
        if (patternsLoadedOnce) return;
        patternsLoadedOnce = true;
        if (!savePatterns.get()) return;

        File f = getPatternFile();
        if (!f.exists()) return;

        try (FileReader r = new FileReader(f)) {
            PatternConfig cfg = GSON.fromJson(r, PatternConfig.class);
            if (cfg == null) return;
            if (valid(cfg.pattern1)) pattern1 = cfg.pattern1;
            if (valid(cfg.pattern2)) pattern2 = cfg.pattern2;
            if (valid(cfg.pattern3)) pattern3 = cfg.pattern3;
            if (valid(cfg.pattern4)) pattern4 = cfg.pattern4;
            if (valid(cfg.pattern5)) pattern5 = cfg.pattern5;
            if (valid(cfg.pattern6)) pattern6 = cfg.pattern6;
            info("Highway-Clogger patterns loaded.");
        } catch (Exception e) {
            error("Failed to load patterns: " + e.getMessage());
        }
    }

    private void savePatternsToFile() {
        if (!savePatterns.get()) return;
        PatternConfig cfg = new PatternConfig();
        cfg.pattern1 = pattern1; cfg.pattern2 = pattern2;
        cfg.pattern3 = pattern3; cfg.pattern4 = pattern4;
        cfg.pattern5 = pattern5; cfg.pattern6 = pattern6;
        try (FileWriter w = new FileWriter(getPatternFile())) {
            GSON.toJson(cfg, w);
            info("Highway-Clogger patterns saved.");
        } catch (Exception e) {
            error("Failed to save patterns: " + e.getMessage());
        }
    }

    private static boolean valid(boolean[][] p) {
        return p != null && p.length == 5 && p[0].length == 7;
    }

    // ── Lifecycle ──────────────────────────────────────────────────────────────
    @Override
    public void onActivate() {
        if (mc.player == null || mc.world == null) {
            warning("Player/world not loaded — cannot activate.");
            toggle();
            return;
        }

        if (mode.get() == Mode.Ebounce) initEbounceState();
        else initHighwayState();
        info("HighwayGrief enabled (%s).", mode.get());
    }

    private void onModeChanged() {
        if (!isActive() || mc.player == null || mc.world == null) return;
        if (mode.get() == Mode.HighwayClogger) {
            cleanupEbounceState();
            initHighwayState();
        } else {
            cleanupHighwayState();
            initEbounceState();
        }
        info("HighwayGrief mode: %s.", mode.get());
    }

    private void cleanupHighwayState() {
        placedBlocks.clear();
        BaritoneState.groundWalking = false;
        if (ensureBaritoneAvailable(false)) {
            try { BaritoneInterface.cancelAll(); } catch (Throwable ignored) {}
        }
        BaritoneState.pathing = false;
        BaritoneState.needsPathingCheck = false;
        SetbackMonitor.get().reset();
        miningEchestPos = null;
        pendingBaritone = false;
        pendingBaritoneTicks = 0;
        buildStep = 0;
        walkTicks = 0;
        patternCompleteTime = 0;
    }

    private void cleanupEbounceState() {
        ebLastPos = null;
        ebLastPlaceMs = 0L;
        ebPendingTargets.clear();
        ebHasWarnedLowInventory = false;
        if (ebHuntAddonDetected) {
            ebRestoreHuntAddonState();
        }
        ebHuntAddonDetected = false;
        ebElytraFlyWasEnabled = false;
        ebFreeLookWasEnabled = false;
    }

    private void initHighwayState() {
        StatsHandler.reset();

        buildStep           = 0;
        currentPatternIndex = ensurePatternIndex(1);
        walkTicks           = 0;
        state               = State.BUILDING;
        placedBlocks.clear();
        detectedHighway     = null;
        detectedAxis        = null;
        detectedDiagonal    = false;
        pendingBaritone     = false;
        lastPlaceTime       = 0;
        patternCompleteTime = 0;

        runDetection(true);
        detectPinnedHotbarSlot();
        savePatternsToFile();

        baritoneAvailable   = BaritoneInterface.isBaritoneAvailable();
        lastBaritoneCheckMs = System.currentTimeMillis();
        baritoneWarned      = false;

        if (suppressBaritoneChat.get()) {
            try {
                BaritoneInterface.setSetting("chatControl", false);
                BaritoneInterface.setSetting("chatDebug", false);
            } catch (Throwable ignored) {}
        }

        if (baritoneAvailable) {
            info("Baritone detected — auto-walk ready.");
        } else if (autoWalk.get()) {
            warning("Baritone not found — auto-walk will be skipped. Install Baritone or disable auto-walk.");
            baritoneWarned = true;
        }
    }

    private void initEbounceState() {
        ebLastPos = null;
        ebLastPlaceMs = 0L;
        ebPendingTargets.clear();
        ebHasWarnedLowInventory = false;

        Block targetBlock = ebBlock.get();
        if (HotbarSupply.getTotalCount(targetBlock) <= 0) {
            warning("No " + targetBlock.getName().getString() + " blocks in inventory.");
        }

        if (ebHuntAddonIntegration.get()) {
            ebCaptureHuntAddonState();
        }
    }

    // ── Highway detection ──────────────────────────────────────────────────────
    private void runDetection(boolean quietOnFailure) {
        if (mc.player == null || mc.world == null) return;

        detectedHighway = HighwayDetector.detect(mc, detectionConfidence.get().floatValue(),
                detectRingRoads.get(), detectDiamondRoads.get());

        if (detectedHighway != null) {
            initialFacing    = detectedHighway.facingDirection;
            detectedAxis     = detectedHighway.axis;
            detectedDiagonal = detectedHighway.diagonal;
            ChatUtils.info("HighwayClogger: detected %s", detectedHighway);
        } else {
            // Fall back to player facing + manual override
            initialFacing    = mc.player.getHorizontalFacing();
            detectedAxis     = null;
            detectedDiagonal = false;
            if (!quietOnFailure) {
                ChatUtils.warning("HighwayClogger: no highway detected (confidence below %.0f%%). Using player facing as fallback.",
                        detectionConfidence.get() * 100);
            } else {
                warning("No highway detected — falling back to player facing. Check Detection settings or reposition.");
            }
        }
    }

    private boolean isDetectedDiagonal() {
        return detectedDiagonal || diagonalBuilding.get();
    }

    private void scanAndMineEchestsAhead() {
        if (mc.player == null || mc.world == null) return;

        BlockPos playerPos = mc.player.getBlockPos();
        int fwdDx, fwdDz, perpDx, perpDz;
        if (detectedAxis != null) {
            fwdDx  = detectedAxis.stepDx;
            fwdDz  = detectedAxis.stepDz;
            perpDx = detectedAxis.perpDx();
            perpDz = detectedAxis.perpDz();
        } else {
            Direction f = initialFacing != null ? initialFacing : mc.player.getHorizontalFacing();
            fwdDx  = f.getOffsetX();
            fwdDz  = f.getOffsetZ();
            perpDx = f.rotateYClockwise().getOffsetX();
            perpDz = f.rotateYClockwise().getOffsetZ();
        }

        int halfWidth = detectedHighway != null ? (detectedHighway.width / 2) : 2;

        for (int dist = 1; dist <= mineScanDistance.get(); dist++) {
            for (int side = -halfWidth; side <= halfWidth; side++) {
                int bx = playerPos.getX() + fwdDx * dist + perpDx * side;
                int bz = playerPos.getZ() + fwdDz * dist + perpDz * side;
                for (int dy = 0; dy <= 1; dy++) {
                    BlockPos check = new BlockPos(bx, playerPos.getY() + dy, bz);
                    if (mc.player.getEyePos().distanceTo(check.toCenterPos()) > 5.5) continue;
                    if (mc.world.getBlockState(check).getBlock() == Blocks.ENDER_CHEST) {
                        mineEchest(check);
                        return; // one block at a time
                    }
                }
            }
        }
    }

    private void mineEchest(BlockPos pos) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        // Block already gone — clear state
        if (mc.world.getBlockState(pos).getBlock() != Blocks.ENDER_CHEST) {
            if (pos.equals(miningEchestPos)) miningEchestPos = null;
            return;
        }

        // Select best tool and start/continue breaking
        ToolManager.findBestPickaxeSlot(pos);
        if (!pos.equals(miningEchestPos)) {
            miningEchestPos = pos;
            mc.interactionManager.attackBlock(pos, Direction.UP);
        } else {
            mc.interactionManager.updateBlockBreakingProgress(pos, Direction.UP);
        }
    }

    @Override
    public void onDeactivate() {
        if (mode.get() == Mode.HighwayClogger) cleanupHighwayState();
        else cleanupEbounceState();
        info("HighwayGrief disabled.");
    }

    // ── Tick (main state machine) ──────────────────────────────────────────────
    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.player == null || mc.world == null || mode.get() != Mode.HighwayClogger) return;

        SetbackMonitor.get().tick(mc);

        if (rescanKey.get().isPressed()) runDetection(false);

        StatsHandler.onTick();

        if (autoMineEchests.get()) scanAndMineEchestsAhead();

        switch (state) {
            case BUILDING               -> build();
            case PATTERN_COMPLETE_DELAY -> handlePatternCompleteDelay();
            case WALKING                -> walk();
            case WAITING                -> waitState();
        }
    }

    // ── Ebounce tick ───────────────────────────────────────────────────────────
    @EventHandler
    private void onEbounceTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mode.get() != Mode.Ebounce) return;

        ClientPlayerEntity p = mc.player;
        Block targetBlock = ebBlock.get();

        // Only stop when the configured block is completely gone; any positive
        // count is enough to place. Replenishment is handled separately below.
        int totalCount = HotbarSupply.getTotalCount(targetBlock);
        if (totalCount <= 0) {
            ebPendingTargets.clear();
            if (ebHuntAddonIntegration.get() && ebHuntAddonDetected) {
                ebDisableHuntModules();
            }
            return;
        }

        int warningThreshold = ebReplenishThreshold.get() + 64;
        if (totalCount >= warningThreshold) {
            ebHasWarnedLowInventory = false;
        } else if (ebLowInventoryWarning.get() && !ebHasWarnedLowInventory) {
            ebHasWarnedLowInventory = true;
            ChatUtils.warning("Low inventory: " + totalCount + " blocks remaining");
            p.playSound(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 1.0f, 1.0f);
        }

        if (ebAutoReplenish.get()) {
            // Move blocks into the hotbar / refill a low hotbar stack.
            HotbarSupply.ensureHotbarStack(HotbarSupply.blockIs(targetBlock), ebReplenishThreshold.get(), false);
        }

        // Execute one queued placement per delay interval so packets are never burst.
        ebProcessPendingPlacement(p, targetBlock);

        Vec3d now = com.griefkit.utils.CompatUtils.getEntityPos(p);
        if (ebLastPos == null) {
            ebLastPos = now;
            ebScheduleBatch(p, ebPlacementsPerMove.get());
            return;
        }

        double moved = now.distanceTo(ebLastPos);
        if (moved >= ebMoveThreshold.get()) {
            ebLastPos = now;
            ebScheduleBatch(p, ebPlacementsPerMove.get());
        }
    }

    private void ebProcessPendingPlacement(ClientPlayerEntity p, Block targetBlock) {
        if (ebPendingTargets.isEmpty() || mc.world == null) return;
        long nowMs = System.currentTimeMillis();
        if (nowMs - ebLastPlaceMs < ebPlaceDelay.get()) return;

        Predicate<ItemStack> matcher = HotbarSupply.blockIs(targetBlock);
        var inHotbar = InvUtils.findInHotbar(matcher);
        if (!inHotbar.found()) return;
        int slot = inHotbar.slot();
        if (slot < 0 || slot > 8 || !matcher.test(p.getInventory().getStack(slot))) return;

        while (!ebPendingTargets.isEmpty()) {
            BlockPos target = ebPendingTargets.pollFirst();
            if (target == null) return;

            // Re-validate at execution time: the target may have been filled or
            // may have fallen out of reach while the player kept moving.
            if (!mc.world.getBlockState(target).isReplaceable()) continue;
            if (p.getEyePos().squaredDistanceTo(Vec3d.ofCenter(target)) > EB_REACH * EB_REACH) continue;

            GoonerPlacement.wallGoonerPlace(target, false, slot);
            ebLastPlaceMs = nowMs;
            return;
        }
    }

    private void ebScheduleBatch(ClientPlayerEntity p, int count) {
        Vec3d forward;
        if (mc.world == null) {
            return;
        }
        Vec3d vel = p.getVelocity();
        Vec3d moveDir = new Vec3d(vel.x, 0.0, vel.z);
        if (moveDir.lengthSquared() > 1.0E-6) {
            forward = moveDir.normalize();
        } else {
            float yaw = p.getYaw();
            float yawRad = yaw * ((float) Math.PI / 180);
            forward = new Vec3d(-MathHelper.sin(yawRad), 0.0, MathHelper.cos(yawRad)).normalize();
        }
        Vec3d behind = forward.negate();
        Vec3d right = new Vec3d(-behind.z, 0.0, behind.x);
        BlockPos base = p.getBlockPos();
        int minB = Math.min(ebBackMin.get(), ebBackMax.get());
        int maxB = Math.max(ebBackMin.get(), ebBackMax.get());
        int w = ebHalfWidth.get();
        int h = ebHeight.get();

        for (int i = 0; i < count; ++i) {
            if (ebPendingTargets.size() >= EB_MAX_PENDING) break;
            if (ebRng.nextDouble() > ebChance.get()) continue;
            int back = ebRandInt(minB, maxB);
            int lateral = w == 0 ? 0 : ebRandInt(-w, w);
            int up = h <= 1 ? 0 : ebRandInt(0, h - 1);
            Vec3d offset = behind.multiply(back).add(right.multiply(lateral)).add(0.0, up, 0.0);
            BlockPos target = BlockPos.ofFloored(new Vec3d(base.getX() + 0.5, base.getY(), base.getZ() + 0.5).add(offset));

            if (target.getX() == base.getX() && target.getZ() == base.getZ() && target.getY() == base.getY()) continue;
            if (p.getEyePos().squaredDistanceTo(Vec3d.ofCenter(target)) > EB_REACH * EB_REACH) continue;
            if (ebRequireReplaceableNow.get() && !mc.world.getBlockState(target).isReplaceable()) continue;
            if (ebPendingTargets.contains(target)) continue;

            ebPendingTargets.addLast(target);
        }
    }

    private int ebRandInt(int a, int b) {
        if (a == b) {
            return a;
        }
        int lo = Math.min(a, b);
        int hi = Math.max(a, b);
        return lo + ebRng.nextInt(hi - lo + 1);
    }

    // ── Ebounce Hunt addon integration ─────────────────────────────────────────
    /**
     * Check if Hunt addon is loaded by looking for its main class.
     * Returns true if com.stash.hunt.Addon is present.
     */
    private boolean ebIsHuntAddonLoaded() {
        try {
            Class.forName("com.stash.hunt.Addon");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * Capture the state of Hunt addon modules when clogger is enabled.
     * Only acts if Hunt addon is detected.
     */
    private void ebCaptureHuntAddonState() {
        ebHuntAddonDetected = false;
        ebElytraFlyWasEnabled = false;
        ebFreeLookWasEnabled = false;

        // First check if Hunt addon is loaded
        if (!ebIsHuntAddonLoaded()) {
            return;
        }

        try {
            // Check for Hunt addon's ElytraFlyPlusPlus module
            Module elytraFly = Modules.get().get("elytraflyplusplus");
            if (elytraFly != null) {
                ebHuntAddonDetected = true;
                ebElytraFlyWasEnabled = elytraFly.isActive();
            }

            // Check for baseline Meteor's Freelook module
            Module freeLook = Modules.get().get("freelook");
            if (freeLook != null) {
                ebFreeLookWasEnabled = freeLook.isActive();
            }
        } catch (Exception e) {
            // Hunt addon not present or modules not found - silent fail
        }
    }

    /**
     * Restore Hunt addon module states when clogger is disabled.
     * Only restores if modules were previously enabled.
     */
    private void ebRestoreHuntAddonState() {
        try {
            // Restore ElytraFlyPlusPlus if it was enabled
            if (ebElytraFlyWasEnabled) {
                Module elytraFly = Modules.get().get("elytraflyplusplus");
                if (elytraFly != null && !elytraFly.isActive()) {
                    elytraFly.toggle();
                }
            }

            // Restore Freelook if it was enabled
            if (ebFreeLookWasEnabled) {
                Module freeLook = Modules.get().get("freelook");
                if (freeLook != null && !freeLook.isActive()) {
                    freeLook.toggle();
                }
            }
        } catch (Exception e) {
            // Silent fail if modules not found
        }
    }

    /**
     * Disable Hunt addon modules when clogger stops placing.
     * Called when we run out of blocks and can't continue.
     */
    private void ebDisableHuntModules() {
        try {
            // Disable ElytraFlyPlusPlus if active
            Module elytraFly = Modules.get().get("elytraflyplusplus");
            if (elytraFly != null && elytraFly.isActive()) {
                elytraFly.toggle();
                ChatUtils.info("Disabled ElytraFlyPlusPlus (out of blocks)");
            }

            // Disable Freelook if active
            Module freeLook = Modules.get().get("freelook");
            if (freeLook != null && freeLook.isActive()) {
                freeLook.toggle();
                ChatUtils.info("Disabled Freelook (out of blocks)");
            }
        } catch (Exception e) {
            // Silent fail if modules not found
        }
    }

    // ── 3-D render overlay ────────────────────────────────────────────────────
    @EventHandler
    private void onRender(Render3DEvent event) {
        if (!renderOverlay.get() || mc.player == null || mode.get() != Mode.HighwayClogger) return;

        Direction facing = initialFacing != null ? initialFacing : mc.player.getHorizontalFacing();
        // Cardinal fallback: build toward origin = opposite of facing direction
        BlockPos  start  = mc.player.getBlockPos().offset(facing.getOpposite(), 2);
        currentPatternIndex = ensurePatternIndex(currentPatternIndex);

        boolean[][] pat = getPatternByIndex(currentPatternIndex);
        BlockPos playerPos = mc.player.getBlockPos();

        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                if (!pat[4 - i][j]) continue;

                BlockPos pos = computeBlockPos(playerPos, start, facing, i, j);

                SettingColor side, line;
                if (renderMode.get() == RenderMode.RedGreen) {
                    boolean placed = placedBlocks.contains(pos);
                    side = new SettingColor(placed ? 0 : 255, placed ? 255 : 0, 0, 50);
                    line = new SettingColor(placed ? 0 : 255, placed ? 255 : 0, 0, 255);
                } else {
                    side = sideColor.get();
                    line = lineColor.get();
                }

                event.renderer.box(pos, side, line, shapeMode.get(), 0);
            }
        }
    }

    // ── Build state ───────────────────────────────────────────────────────────
    private void build() {
        // Pause during and immediately after a Grim server-issued setback (teleport-back).
        // Sending placement packets while position-corrected causes further flags.
        if (!SetbackMonitor.get().isCalm() || SetbackMonitor.get().recentSetbackCount(40) > 0) return;

        if (System.currentTimeMillis() - lastPlaceTime < placeDelay.get()) return;

        Direction facing = initialFacing != null ? initialFacing : mc.player.getHorizontalFacing();
        BlockPos  start  = mc.player.getBlockPos().offset(facing, 2);
        currentPatternIndex = ensurePatternIndex(currentPatternIndex);

        boolean[][] pat     = getPatternByIndex(currentPatternIndex);
        final int   required = countTrue(pat);

        if (required == 0) {
            patternCompleteTime = System.currentTimeMillis();
            state = State.PATTERN_COMPLETE_DELAY;
            return;
        }

        BlockPos playerPos = mc.player.getBlockPos();

        for (; buildStep < 35 && placedBlocks.size() < required; buildStep++) {
            int col = buildStep % 7;
            int row = buildStep / 7;
            if (!pat[4 - row][col]) continue;

            BlockPos pos       = computeBlockPos(playerPos, start, facing, row, col);
            Block    needBlock = getBlockForCurrentPattern();

            if (!ensurePinnedHotbarBlock(needBlock, true)) {
                // If we genuinely have no blocks anywhere, stop. Otherwise just wait a tick
                // for a pending InvUtils.move() to complete before retrying placement.
                if (HotbarSupply.getTotalCount(needBlock) <= 0) {
                    error("Out of " + needBlock.getName().getString() + " — disabling.");
                    toggle();
                }
                return;
            }

            if (!mc.world.getBlockState(pos).isReplaceable()) {
                // If auto-mine is on and it's an ender chest, break it with interactionManager.
                if (autoMineEchests.get() && mc.world.getBlockState(pos).getBlock() == Blocks.ENDER_CHEST) {
                    mineEchest(pos);
                    return; // wait for it to break; step index stays, retry next tick
                }
                if (!placedBlocks.contains(pos)) placedBlocks.add(pos);
                if (placedBlocks.size() >= required) break;
                continue;
            }

            if (placeBlock(pos)) {
                if (!placedBlocks.contains(pos)) placedBlocks.add(pos);
                lastPlaceTime = System.currentTimeMillis();
                buildStep++;
                return; // one placement per tick
            } else {
                return; // placement failed; retry next tick
            }
        }

        if (placedBlocks.size() >= required || buildStep >= 35) {
            patternCompleteTime = System.currentTimeMillis();
            state = State.PATTERN_COMPLETE_DELAY;
        }
    }

    // ── Pattern-complete delay / walk trigger ─────────────────────────────────
    private void handlePatternCompleteDelay() {
        // If we planted a hole-patch block, wait 1 tick before calling Baritone
        if (pendingBaritone) {
            if (pendingBaritoneTicks-- > 0) return;
            pendingBaritone = false;

            if (!autoWalk.get() || !ensureBaritoneAvailable(true)) {
                state     = State.WAITING;
                walkTicks = patternDelay.get();
                return;
            }
            try {
                if (!BaritoneInterface.isActive()) {
                    doStepRelative(pendingFacing, pendingDiagonal, pendingBlocks);
                }
                state     = State.WALKING;
                walkTicks = patternDelay.get();
            } catch (Throwable t) {
                warning("Baritone walk failed: %s", t.getMessage());
                state     = State.WAITING;
                walkTicks = patternDelay.get();
            }
            return;
        }

        if (System.currentTimeMillis() - patternCompleteTime < autoWalkDelay.get()) return;

        if (autoWalk.get() && ensureBaritoneAvailable(true)) {
            startBaritoneWalk();
            state = pendingBaritone ? State.PATTERN_COMPLETE_DELAY : State.WALKING;
        } else {
            state = State.WAITING;
        }
        walkTicks = patternDelay.get();
    }

    private void startBaritoneWalk() {
        if (!ensureBaritoneAvailable(false) || mc.player == null) return;

        final Direction facing   = initialFacing != null ? initialFacing : mc.player.getHorizontalFacing();
        final boolean   diagonal = isDetectedDiagonal();
        final int       blocks   = 1;

        int patchResult = patchDestinationHole(facing, diagonal, blocks);
        if (patchResult < 0) return; // cannot patch — skip walk

        if (patchResult == 1) {
            // Patch placed — wait 1 tick before walking
            pendingBaritone      = true;
            pendingBaritoneTicks = 1;
            pendingFacing        = facing;
            pendingDiagonal      = diagonal;
            pendingBlocks        = blocks;
            return;
        }

        if (!BaritoneInterface.isActive()) {
            doStepRelative(facing, diagonal, blocks);
        }
    }

    private void doStepRelative(Direction facing, boolean diagonal, int blocks) {
        if (mc.player == null || blocks <= 0) return;

        int dx, dz;
        if (detectedAxis != null) {
            // stepDx/stepDz point AWAY from origin — walk away from origin (+step).
            dx = detectedAxis.stepDx * blocks;
            dz = detectedAxis.stepDz * blocks;
        } else {
            // Cardinal fallback: walk in facing direction (away from origin).
            dx = facing.getOffsetX() * blocks;
            dz = facing.getOffsetZ() * blocks;
            if (diagonal) {
                Direction left = facing.rotateYCounterclockwise();
                dx += left.getOffsetX() * blocks;
                dz += left.getOffsetZ() * blocks;
            }
        }

        BlockPos target = mc.player.getBlockPos().add(dx, 0, dz);
        BaritoneState.groundWalking = true;
        BaritoneInterface.setGoal(target);
    }

    // ── Walk state ─────────────────────────────────────────────────────────────
    private void walk() {
        if (walkTicks-- > 0) return;

        if (!ensureBaritoneAvailable(false)) {
            state     = State.WAITING;
            walkTicks = patternDelay.get();
            return;
        }

        Vec3d velocity = mc.player.getVelocity();
        if (velocity.horizontalLength() > 0.1 || BaritoneInterface.isActive()) {
            walkTicks = 5;
            return;
        }

        BaritoneState.groundWalking = false;

        state     = State.WAITING;
        walkTicks = patternDelay.get();
    }

    // ── Wait state ─────────────────────────────────────────────────────────────
    private void waitState() {
        if (walkTicks-- > 0) return;

        buildStep = 0;
        placedBlocks.clear();

        currentPatternIndex = getNextPatternIndex(currentPatternIndex);

        // Pre-fetch the next pattern's block into the pinned slot while idle
        if (currentPatternIndex >= 1 && currentPatternIndex <= 6) {
            ensurePinnedHotbarBlock(getBlockForCurrentPattern(), false);
        }

        state = State.BUILDING;
    }

    // ── Block position helper ─────────────────────────────────────────────────
    private BlockPos computeBlockPos(BlockPos playerPos, BlockPos start, Direction facing, int row, int col) {
        if (detectedAxis != null) {
            // stepDx/stepDz point AWAY from origin.
            // Build TOWARD origin: base = player - step*2.
            BlockPos base = playerPos.add(-detectedAxis.stepDx * 2, 0, -detectedAxis.stepDz * 2);
            return base.add(detectedAxis.perpDx() * (col - 3), row, detectedAxis.perpDz() * (col - 3));
        }
        // Fallback: no detected axis — use cardinal facing (start already offset opposite to facing).
        return start.add(
            facing.rotateYClockwise().getOffsetX() * (col - 3),
            row,
            facing.rotateYClockwise().getOffsetZ() * (col - 3)
        );
    }

    // ── Pattern index helpers ─────────────────────────────────────────────────
    private int[] getEnabledPatternOrder() {
        List<Integer> order = new ArrayList<>(8);
        order.add(1);
        if (usePattern2.get()) order.add(2);
        if (usePattern3.get()) order.add(3);
        if (usePattern4.get()) order.add(4);
        if (usePattern5.get()) order.add(5);
        if (usePattern6.get()) order.add(6);
        int[] out = new int[order.size()];
        for (int i = 0; i < order.size(); i++) out[i] = order.get(i);
        return out;
    }

    private boolean isPatternEnabled(int index) {
        return switch (index) {
            case 1 -> true;
            case 2 -> usePattern2.get();
            case 3 -> usePattern3.get();
            case 4 -> usePattern4.get();
            case 5 -> usePattern5.get();
            case 6 -> usePattern6.get();
            default -> false;
        };
    }

    private int ensurePatternIndex(int index) {
        int[] order = getEnabledPatternOrder();
        if (order.length == 0) return 1;
        for (int v : order) if (v == index) return index;
        return order[0];
    }

    private int getNextPatternIndex(int index) {
        int[] order = getEnabledPatternOrder();
        if (order.length == 0) return 1;
        for (int i = 0; i < order.length; i++) {
            if (order[i] == index) return order[(i + 1) % order.length];
        }
        return order[0];
    }

    private boolean[][] getPatternByIndex(int index) {
        return switch (index) {
            case 2 -> pattern2;
            case 3 -> pattern3;
            case 4 -> pattern4;
            case 5 -> pattern5;
            case 6 -> pattern6;
            default -> pattern1;
        };
    }

    private Block getBlockForCurrentPattern() {
        return switch (ensurePatternIndex(currentPatternIndex)) {
            case 2 -> pattern2BlockType.get();
            case 3 -> pattern3BlockType.get();
            case 4 -> pattern4BlockType.get();
            case 5 -> pattern5BlockType.get();
            case 6 -> pattern6BlockType.get();
            default -> pattern1BlockType.get();
        };
    }

    private static int countTrue(boolean[][] pat) {
        int c = 0;
        for (boolean[] row : pat) for (boolean v : row) if (v) c++;
        return c;
    }

    // ── Hotbar management ─────────────────────────────────────────────────────
    private int configuredHotbarIndex() {
        return Math.max(0, Math.min(8, placeHotbarSlot.get() - 1));
    }

    private int pinnedHotbarIndex() {
        if (pinnedHotbarSlotRuntime >= 0 && pinnedHotbarSlotRuntime <= 8) return pinnedHotbarSlotRuntime;
        return configuredHotbarIndex();
    }

    private void detectPinnedHotbarSlot() {
        pinnedHotbarSlotRuntime = -1;
        if (mc.player == null) return;
        Block target = pattern1BlockType.get();
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem bi && bi.getBlock() == target) {
                pinnedHotbarSlotRuntime = i;
                return;
            }
        }
        pinnedHotbarSlotRuntime = configuredHotbarIndex();
    }

    private boolean ensurePinnedHotbarBlock(Block block, boolean select) {
        if (mc.player == null) return false;
        int pinned = pinnedHotbarIndex();

        // Already correct — just maybe switch selection
        Predicate<ItemStack> matcher = HotbarSupply.blockIs(block);
        if (matcher.test(mc.player.getInventory().getStack(pinned))) {
            if (select) InvUtils.swap(pinned, false);
            return true;
        }

        // Pull a fresh stack into the hotbar via HotbarSupply
        int slot = HotbarSupply.ensureHotbarStack(matcher, refillThreshold.get(), false);
        if (slot < 0) return false;

        // Verify the slot actually reflects the correct block before we trust it.
        // InvUtils.move() queues a slot-click; if the move hasn't been applied to the
        // client inventory yet this tick, the slot still holds the wrong item and we
        // must not pass that slot to wallGoonerPlace (it would place the wrong block).
        if (!matcher.test(mc.player.getInventory().getStack(slot))) return false;

        pinnedHotbarSlotRuntime = slot;
        if (select) InvUtils.swap(slot, false);
        return true;
    }

    // ── Block placement ───────────────────────────────────────────────────────
    private boolean placeBlock(BlockPos pos) {
        boolean success = GoonerPlacement.wallGoonerPlace(pos, legitRotation.get(), pinnedHotbarIndex());
        if (success) {
            lastPlaceTime = System.currentTimeMillis();
            StatsHandler.recordPlacement(getBlockForCurrentPattern());
        }
        return success;
    }

    // ── Hole patching ─────────────────────────────────────────────────────────
    private int patchDestinationHole(Direction facing, boolean diagonal, int blocks) {
        if (!patchHolesBeforeWalk.get()) return 0;
        if (mc.player == null || mc.world == null) return -1;

        int dx, dz;
        if (detectedAxis != null) {
            // Walk away from origin (+step) — same as doStepRelative.
            dx = detectedAxis.stepDx * blocks;
            dz = detectedAxis.stepDz * blocks;
        } else {
            dx = facing.getOffsetX() * blocks;
            dz = facing.getOffsetZ() * blocks;
            if (diagonal) {
                Direction left = facing.rotateYCounterclockwise();
                dx += left.getOffsetX() * blocks;
                dz += left.getOffsetZ() * blocks;
            }
        }

        BlockPos dest  = mc.player.getBlockPos().add(dx, 0, dz);
        BlockPos below = dest.down();

        Block belowBlock = mc.world.getBlockState(below).getBlock();
        if (holePatchIgnoreBlocks.get().contains(belowBlock)) return 0;
        if (!mc.world.getBlockState(below).isReplaceable())   return 0;

        // Use current pattern block for patching; fall back to pattern 1 if on wither step
        Block patchBlock = (currentPatternIndex >= 1 && currentPatternIndex <= 6)
            ? getBlockForCurrentPattern()
            : pattern1BlockType.get();

        if (!ensurePinnedHotbarBlock(patchBlock, true)) return -1;

        boolean ok = GoonerPlacement.wallGoonerPlace(below, legitRotation.get(), pinnedHotbarIndex());
        return ok ? 1 : -1;
    }

    // ── Baritone availability (throttled check) ────────────────────────────────
    private boolean ensureBaritoneAvailable(boolean logOnChange) {
        long now = System.currentTimeMillis();
        if (now - lastBaritoneCheckMs < BARITONE_RECHECK_MS) return baritoneAvailable;

        boolean prev      = baritoneAvailable;
        baritoneAvailable = BaritoneInterface.isBaritoneAvailable();
        lastBaritoneCheckMs = now;

        if (logOnChange && baritoneAvailable != prev) {
            if (baritoneAvailable) {
                baritoneWarned = false;
                info("Baritone detected — auto-walk enabled.");
            } else if (!baritoneWarned) {
                baritoneWarned = true;
                warning("Baritone not detected — auto-walk will be skipped.");
            }
        }
        return baritoneAvailable;
    }
}
