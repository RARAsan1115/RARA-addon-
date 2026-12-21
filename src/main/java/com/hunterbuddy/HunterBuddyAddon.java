package com.hunterbuddy;

import com.griefkit.GriefKit;
import com.griefkit.features.ThemedCategoryIcons;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Category;
import org.slf4j.Logger;

public final class HunterBuddyAddon {
    public static final Logger LOG = GriefKit.LOG;
    public static final Category HUNT_CATEGORY = Categories.Render;
    public static final Category VISUALS_CATEGORY = Categories.Render;
    public static final Category LOGISTICS_CATEGORY = Categories.Render;
    public static final Category UTILITY_CATEGORY = Categories.Render;

    /** Dedicated category for the SpawnerFarm port (detector, area loader, stash finder). */
    public static final Category SPAWNER_FARM = new Category("SpawnerFarm", ThemedCategoryIcons.randomIcon());

    public static final HudGroup HUD_GROUP = new HudGroup("Render");
    /** Dedicated HUD group for the farm HUDs. */
    public static final HudGroup SPAWNER_FARM_HUD = new HudGroup("SpawnerFarm");

    private HunterBuddyAddon() {}
}
