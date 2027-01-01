package com.griefkit.gui;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorGuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WHorizontalSeparator;
import meteordevelopment.meteorclient.gui.widgets.WTopBar;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WSection;
import meteordevelopment.meteorclient.gui.widgets.containers.WWindow;
import meteordevelopment.meteorclient.gui.widgets.input.WSlider;
import meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.nbt.NbtCompound;

import java.lang.reflect.Field;

public class RaraGuiTheme extends MeteorGuiTheme {
    public static final String NAME = "RARA GUI";
    private static final int ACCENT = 0xFF7B62AA;

    public static int accentColor() {
        return ACCENT;
    }

    public RaraGuiTheme() {
        try {
            Field f = GuiTheme.class.getDeclaredField("name");
            f.setAccessible(true);
            f.set(this, NAME);
        } catch (Throwable ignored) {}
        applyPalette();
    }

    @Override
    public GuiTheme fromTag(NbtCompound tag) {
        GuiTheme theme = super.fromTag(tag);
        applyPalette();
        return theme;
    }

    public void applyPalette() {
        int acc = accentColor();
        int ar = (acc >> 16) & 0xFF;
        int ag = (acc >> 8) & 0xFF;
        int ab = acc & 0xFF;

        color("accent", ar, ag, ab, 255);
        color("checkbox", ar, ag, ab, 255);
        color("plus", 214, 204, 240, 255);
        color("minus", 214, 204, 240, 255);
        color("favorite", 244, 198, 96, 255);

        color("text", 255, 255, 255, 255);
        color("text-secondary-text", 180, 176, 190, 255);
        color("text-highlight", ar, ag, ab, 120);
        color("title-text", 255, 255, 255, 255);
        color("logged-in-text", 124, 206, 154, 255);
        color("placeholder", 130, 126, 140, 255);

        int dr = Math.round(ar * 0.72f);
        int dg = Math.round(ag * 0.72f);
        int db = Math.round(ab * 0.72f);

        states("background", 42, 37, 51, 180, 53, 47, 64, 200, dr, dg, db, 220);
        color("module-background", dr, dg, db, 220);
        states("outline", 12, 10, 16, 255, 12, 10, 16, 255, ar, ag, ab, 255);

        color("separator-text", 180, 176, 190, 255);
        color("separator-center", 255, 255, 255, 64);
        color("separator-edges", 255, 255, 255, 24);

        states("scrollbar", 42, 37, 51, 200, 53, 47, 64, 220, ar, ag, ab, 255);
        states("slider-handle", 255, 255, 255, 255, 255, 255, 255, 255, ar, ag, ab, 255);
        color("slider-left", dr, dg, db, 220);
        color("slider-right", 42, 37, 51, 180);
    }

    @Override
    public WWindow window(WWidget icon, String title) {
        return w(new RaraWidgets.Window(icon, title));
    }

    @Override
    public WTopBar topBar() {
        return w(new RaraWidgets.TopBar());
    }

    @Override
    public WCheckbox checkbox(boolean checked) {
        return w(new RaraWidgets.Checkbox(checked));
    }

    @Override
    public WSlider slider(double value, double min, double max) {
        return w(new RaraWidgets.Slider(value, min, max));
    }

    @Override
    public WSection section(String title, boolean expanded, WWidget headerWidget) {
        return w(new RaraWidgets.Section(title, expanded, headerWidget));
    }

    //? if >=1.21.11 {
    @Override
    public WWidget module(Module module, String title) {
        return w(new RaraWidgets.ModuleRow(module, title));
    }
    //?}

    @Override
    public WHorizontalSeparator horizontalSeparator(String text) {
        return w(new RaraWidgets.Separator(text));
    }

    private void states(String name, int r, int g, int b, int a, int hr, int hg, int hb, int ha, int pr, int pg, int pb, int pa) {
        color(name, r, g, b, a);
        color("hovered-" + name, hr, hg, hb, ha);
        color("pressed-" + name, pr, pg, pb, pa);
    }

    private void color(String name, int r, int g, int b, int a) {
        Setting<?> setting = settings.get(name);
        if (setting instanceof ColorSetting color) color.set(new SettingColor(r, g, b, a));
    }
}
