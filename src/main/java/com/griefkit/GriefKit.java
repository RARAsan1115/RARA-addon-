package com.griefkit;



import com.griefkit.gui.RaraGuiTheme;
import com.griefkit.managers.InventoryManager;

import com.griefkit.modules.*;

import com.griefkit.placement.PlacementManager;

import meteordevelopment.meteorclient.addons.GithubRepo;

import meteordevelopment.meteorclient.addons.MeteorAddon;

import meteordevelopment.meteorclient.gui.GuiThemes;

import meteordevelopment.meteorclient.systems.modules.Category;

import meteordevelopment.meteorclient.systems.modules.Modules;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;



public class GriefKit extends MeteorAddon {

    public static final Logger LOG = LoggerFactory.getLogger("GriefKit");



    public static final Category CATEGORY = new Category("GriefKit");

    public static final Category PVP_UTILITY = new Category("PvP Utility");

    public static final Category HELPERS = new Category("Helpers");

    public static final Category RARASAN1115 = new Category("RARAsan1115");



// 各種マネージャーのインスタンス

    public static final PlacementManager PLACEMENT = new PlacementManager();

    public static final InventoryManager INVENTORY = new InventoryManager();



    @Override

    public void onInitialize() {

        LOG.info("Initializing GriefKit");



// モジュールの登録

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

        Modules.get().add(new BounceSimulation());

        Modules.get().add(new HachimiEffect());
        Modules.get().add(new Graveyard());
        Modules.get().add(new MobGearESP());
        Modules.get().add(new Washere());
        Modules.get().add(new Greeter());

        GuiThemes.add(new RaraGuiTheme());

        Modules.get().add(new KekMine());

        Modules.get().add(new KekNuker());

        Modules.get().add(new ClickGuiPlus());

        Modules.get().add(new PigFly());




        DiscordRPCService.init();

    }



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
