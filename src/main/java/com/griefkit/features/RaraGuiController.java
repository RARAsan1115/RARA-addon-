package com.griefkit.features;

import com.griefkit.gui.RaraGuiScreen;
import com.griefkit.gui.RaraGuiTheme;
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.screens.ModulesScreen;
import meteordevelopment.orbit.EventHandler;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * Opt-in replacement for Meteor's modules screen. The standard Meteor GUI is
 * used for every theme; the RARA custom screen only opens while the RARA GUI
 * theme is selected.
 */
public final class RaraGuiController {
    @EventHandler
    private void onOpenScreen(OpenScreenEvent event) {
        if (!(event.screen instanceof ModulesScreen)) return;
        if (!(GuiThemes.get() instanceof RaraGuiTheme)) return;
        event.cancel();
        mc.execute(() -> mc.setScreen(new RaraGuiScreen()));
    }
}
