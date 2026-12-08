package com.hunterbuddy;

import com.griefkit.GriefKit;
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
    public static final HudGroup HUD_GROUP = new HudGroup("Render");

    private HunterBuddyAddon() {}
}
