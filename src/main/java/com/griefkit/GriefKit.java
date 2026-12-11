package com.griefkit;

import com.griefkit.features.ThemedCategoryIcons;
import com.griefkit.gui.RaraGuiTheme;
import com.griefkit.gui.themes.*;
import com.griefkit.managers.InventoryManager;
import com.griefkit.modules.*;
import com.griefkit.placement.PlacementManager;

//? if >=1.21.9 {
import com.hunterbuddy.hud.ChunkRadarHud;
import com.hunterbuddy.modules.ChunkRadar;
import com.hunterbuddy.modules.DroneCamera;
import com.hunterbuddy.modules.Shader;
import com.hunterbuddy.modules.Skybox;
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
import meteordevelopment.meteorclient.utils.PostInit;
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
        Modules.get().add(new FakeFly());
        Modules.get().add(new MapPlacer());
        Modules.get().add(new HachimiEffect());
        Modules.get().add(new Graveyard());
        Modules.get().add(new ArtWebhook());
        Modules.get().add(new FlightTrail());
        Modules.get().add(new PortalTracker());
        Modules.get().add(new PortalSpawnESP());
        Modules.get().add(new MobGearESP());
        Modules.get().add(new Washere());
        Modules.get().add(new TitleScreenTweaks());
        Modules.get().add(new Greeter());

        GuiThemes.add(new RaraGuiTheme());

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
        Modules.get().add(new ClickGuiPlus());

        //? if >=1.21.9 {
        Modules.get().add(new Shader());
        Modules.get().add(new Skybox());
        Modules.get().add(new DroneCamera());
        //?}

        Modules.get().add(new PigFly());

        DiscordRPCService.init();

        // Themed Category Icons: rerolls our category icons every 30 minutes.
        MeteorClient.EVENT_BUS.subscribe(new ThemedCategoryIcons());
    }

    /**
     * Title Screen Tweaks is meant to run in the background without the user
     * having to enable it manually. Meteor loads the saved config after addon
     * initialisation, so the defaults are re-applied here (post-config).
     */
    @PostInit
    public static void enableTitleScreenTweaks() {
        TitleScreenTweaks tweaks = Modules.get().get(TitleScreenTweaks.class);
        if (tweaks == null) return;

        if (!tweaks.greenSplashText.get()) tweaks.greenSplashText.set(true);
        if (!tweaks.rotateSplashText.get()) tweaks.rotateSplashText.set(true);
        if (!tweaks.directConnectButton.get()) tweaks.directConnectButton.set(true);
        if (!tweaks.isActive()) tweaks.toggle();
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
    }
    //?}

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
        Modules.registerCategory(RARASAN1115);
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
