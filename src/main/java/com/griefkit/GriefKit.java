package com.griefkit;

import com.griefkit.features.ThemedCategoryIcons;
import com.griefkit.gifhud.GifHud;
import com.griefkit.gui.RaraGuiTheme;
import com.griefkit.gui.themes.*;
import com.griefkit.managers.InventoryManager;
import com.griefkit.modules.*;
import com.griefkit.placement.PlacementManager;
import com.griefkit.utils.KekSupport;

//? if >=1.21.9 {
import com.griefkit.hud.LootLensHud;
import com.griefkit.modules.trident.Trident;
import com.griefkit.utils.SeenStore;
import com.hunterbuddy.HunterBuddyAddon;
import com.hunterbuddy.hud.ChunkRadarHud;
import com.hunterbuddy.hud.SpawnerFarmHud;
import com.hunterbuddy.hud.SpawnerRunHud;
import com.hunterbuddy.hud.SpiralCoverageHud;
import com.hunterbuddy.modules.ChunkRadar;
import com.hunterbuddy.modules.AutoEatSync;
import com.hunterbuddy.modules.DroneCamera;
import com.hunterbuddy.modules.HMine;
import com.hunterbuddy.modules.Shader;
import com.hunterbuddy.modules.Skybox;
import com.hunterbuddy.modules.SpawnerDetector;
import com.hunterbuddy.modules.StashFinder;
import com.hunterbuddy.modules.regear.arealoader.AreaLoader;
import com.hunterbuddy.render.HbGlowShader;
import net.fabricmc.loader.api.FabricLoader;
//?} 
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GriefKit extends MeteorAddon {
    public static final Logger LOG = LoggerFactory.getLogger("GriefKit");

    public static final Category CATEGORY = new Category("GriefKit", ThemedCategoryIcons.randomIcon());
    public static final Category PVP_UTILITY = new Category("PvP Utility");
    public static final Category HELPERS = new Category("Helpers");
    public static final Category RARASAN1115 = new Category("RARASan1115", ThemedCategoryIcons.randomIcon());

    // Managers
    public static final PlacementManager PLACEMENT = new PlacementManager();
    public static final InventoryManager INVENTORY = new InventoryManager();

    @Override
    public void onInitialize() {
        LOG.info("Initializing GriefKit");

        // Meteor only registers an Orbit lambda factory for the addon package
        // ("com.griefkit"). The HunterBuddy port lives in "com.hunterbuddy", so
        // register a factory for that prefix before any of its classes subscribe.
        MeteorClient.EVENT_BUS.registerLambdaFactory("com.hunterbuddy",
            (lookupInMethod, klass) -> (java.lang.invoke.MethodHandles.Lookup) lookupInMethod.invoke(null, klass, java.lang.invoke.MethodHandles.lookup()));

        // Modules
        Modules.get().add(new AntiRegear());
        Modules.get().add(new Cross());
        Modules.get().add(new eBounceClogger());
        Modules.get().add(new GoonerWither());
        Modules.get().add(new HighwayClogger());
        Modules.get().add(new LazyClogger());
        Modules.get().add(new ShulkerDumper());
        Modules.get().add(new Wither());
        Modules.get().add(new AntiPiston());
        Modules.get().add(new AntiMace());
        Modules.get().add(new ReKit());
        Modules.get().add(new AutoEZ());
        Modules.get().add(new PistonCrystal());
        Modules.get().add(new MapPlacer());
        Modules.get().add(new HachimiEffect());
        Modules.get().add(new Graveyard());
        Modules.get().add(new ArtWebhook());
        Modules.get().add(new FlightTrail());
        Modules.get().add(new PortalTracker());
        Modules.get().add(new PortalSpawnESP());
        Modules.get().add(new MobGearESP());
        Modules.get().add(new Washere());
        // Title Screen Tweaks now runs in the background without a module entry.
        TitleScreenTweaks.INSTANCE.applyDefaults();
        Modules.get().add(new Greeter());
        // Ported from PlumbillerPublic: skin-layer flicker and whisper HTML logging.
        Modules.get().add(new SkinFlicker());
        Modules.get().add(new WhisperLogger());
        // Ported from Yamipublic: silent server-side spin.
        Modules.get().add(new SpinBot());
        // Ported from Musheor 1.7.3: inventory cleaner and inventory manager (inv-manager).
        Modules.get().add(new InvManager());
        Modules.get().add(new InventoryCleaner());
        Modules.get().add(new ZenithPearl());

        GuiThemes.add(new RaraGuiTheme());

        // kawaii-addon GIF HUDs (+ the two attached videos converted to GIF).
        Hud.get().register(GifHud.INFO);

        // Custom GUI themes ported from Stardust.
        GuiThemes.add(DarkTheme.INSTANCE);
        GuiThemes.add(SnowyTheme.INSTANCE);
        GuiThemes.add(LambdaTheme.INSTANCE);
        GuiThemes.add(StardustTheme.INSTANCE);
        GuiThemes.add(MidnightTheme.INSTANCE);
        GuiThemes.add(PhosphorTheme.INSTANCE);
        GuiThemes.add(MonochromeTheme.INSTANCE);

        //? if >=1.21.9 {
        // HunterBuddy render ports (1.21.11 render pipeline only).
        MeteorClient.EVENT_BUS.subscribe(HbGlowShader.class);
        registerChunkRadar();
        //?}

        Modules.get().add(new KekMine());
        Modules.get().add(new KekNuker());
        KekSupport.init();
        Modules.get().add(new ClickGuiPlus());

        //? if >=1.21.9 {
        Modules.get().add(new Shader());
        Modules.get().add(new Skybox());
        Modules.get().add(new DroneCamera());
        // Tim ports (modern-only APIs): Raidar in Render, Ringmaster as Builder
        // in World, Detonova as Bomber in GriefKit, Manuscript as SignBook in Misc,
        // Loot Lens and Dungeon Assistant in Render, Groundwork replacing Meteor's Scaffold.
        Modules.get().add(new Raidar());
        Modules.get().add(new Ringmaster());
        Modules.get().add(new Detonova());
        Modules.get().add(new DungeonAssistant());
        Modules.get().add(new Groundwork());
        Modules.get().add(new Manuscript());
        Modules.get().add(new LootLens());
        Hud.get().register(LootLensHud.INFO);
        // JJ's Tools ports: Portal Print Detector and Portal Scraps scan the Nether,
        // Rare Item Highlighter paints rare/anomalous items in container slots.
        SeenStore.init();
        Modules.get().add(new PortalPrintDetector());
        Modules.get().add(new PortalScraps());
        Modules.get().add(new RareItemHighlighter());
        //?}

        Modules.get().add(new PigFly());
        Modules.get().add(new Trident());
        Modules.get().add(new Disabler());
        Modules.get().add(new MaceKill());

        DiscordRPCService.init();

        // Themed Category Icons: rerolls our category icons every 30 minutes.
        MeteorClient.EVENT_BUS.subscribe(new ThemedCategoryIcons());
    }

    //? if >=1.21.9 {
    /**
     - ChunkRadar talks to XaeroPlus and Xaero's map mods directly. Register it only when
     - those mods are installed, otherwise the class load would fail with NoClassDefFoundError.
     */
    private static void registerChunkRadar() {
        FabricLoader loader = FabricLoader.getInstance();
        if (!loader.isModLoaded("xaerominimap") || !loader.isModLoaded("xaeroworldmap") || !loader.isModLoaded("xaeroplus")) {
            LOG.warn("chunk-radar disabled: Xaero's Minimap, Xaero's World Map and XaeroPlus are required.");
            return;
        }

        Hud.get().register(ChunkRadarHud.INFO);
        Modules.get().add(new ChunkRadar());
        // Portal Skip Finder reads XaeroPlus seen-chunk data, so it lives under
        // the same Xaero/XaeroPlus availability check.
        Modules.get().add(new PortalSkipFinder());
        registerSpawnerFarm();
    }

    /**
     - SpawnerFarm / StashFinder port. Needs Baritone for the area loader and both
     - Xaero mods plus XaeroPlus for {@code MapUtil} waypoints.
     */
    private static void registerSpawnerFarm() {
        FabricLoader loader = FabricLoader.getInstance();
        // Meteor ships its own Baritone fork whose mod id is "baritone-meteor".
        // Standalone Baritone uses "baritone", and some builds expose "baritone-api".
        if (!isBaritoneLoaded(loader)) {
            LOG.warn("SpawnerFarm disabled: Baritone is required for AreaLoader pathing.");
            return;
        }

        Modules.get().add(new SpawnerDetector());
        Modules.get().add(new AreaLoader());
        Modules.get().add(new StashFinder());
        // SpawnerDetector's auto-farm drives HMine for breaking and AutoEatSync for
        // gap-apple recovery, so both ship with it in this category.
        Modules.get().add(new HMine());
        Modules.get().add(new AutoEatSync());

        Hud.get().register(SpawnerFarmHud.INFO);
        Hud.get().register(SpawnerRunHud.INFO);
        Hud.get().register(SpiralCoverageHud.INFO);
    }

    /** Meteor's Baritone fork registers as {@code baritone-meteor}, not {@code baritone}. */
    private static boolean isBaritoneLoaded(FabricLoader loader) {
        return loader.isModLoaded("baritone")
            || loader.isModLoaded("baritone-meteor")
            || loader.isModLoaded("baritone-api");
    }
    //?}

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
        Modules.registerCategory(RARASAN1115);
        //? if >=1.21.9 {
        // Meteor only allows category registration from this callback. The
        // SpawnerFarm modules themselves are added later, once the optional
        // Baritone / Xaero dependencies have been checked.
        Modules.registerCategory(HunterBuddyAddon.SPAWNER_FARM);
        //?}
    }

    @Override
    public String getPackage() {
        return "com.griefkit";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("leonetics", "griefkit");
    }
}
