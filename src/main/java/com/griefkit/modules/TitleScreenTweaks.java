package com.griefkit.modules;

import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;

/**
 * Ported from Stardust's "Title Screen Tweaks" config feature.
 *
 * <p>Provides the green splash text, splash text rotation and the 2b2t direct
 * connect button. The mixins consult {@link #INSTANCE} so the settings only
 * take effect while the module is active.</p>
 */
public class TitleScreenTweaks extends Module {
    public static TitleScreenTweaks INSTANCE;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    public final Setting<Boolean> greenSplashText = sgGeneral.add(new BoolSetting.Builder()
        .name("green-splash-text")
        .description("Makes the title screen splash texts green.")
        .defaultValue(true)
        .build()
    );

    public final Setting<Boolean> rotateSplashText = sgGeneral.add(new BoolSetting.Builder()
        .name("rotate-splash-text")
        .description("Picks a new random splash text every 20 seconds.")
        .defaultValue(true)
        .build()
    );

    public final Setting<Boolean> directConnectButton = sgGeneral.add(new BoolSetting.Builder()
        .name("direct-connect-button")
        .description("Adds a button to the title screen that directly connects to 2b2t.org.")
        .defaultValue(true)
        .build()
    );

    public TitleScreenTweaks() {
        super(Categories.Render, "title-screen-tweaks", "2b2t-themed changes to the title screen.");
        INSTANCE = this;
    }

    public boolean greenSplashText() {
        return greenSplashText.get();
    }

    public boolean rotateSplashText() {
        return rotateSplashText.get();
    }

    public boolean directConnectButton() {
        return directConnectButton.get();
    }
}
