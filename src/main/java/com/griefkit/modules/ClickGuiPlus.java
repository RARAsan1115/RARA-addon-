package com.griefkit.modules;

import com.griefkit.GriefKit;
import com.griefkit.gui.RaraGuiScreen;
import com.griefkit.gui.RaraGuiTheme;
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.screens.ModulesScreen;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;

public class ClickGuiPlus extends Module {
    public enum Mode {
        RaraGui("RARA GUI"),
        Meteor("Meteor");

        private final String themeName;

        Mode(String themeName) {
            this.themeName = themeName;
        }

        @Override
        public String toString() {
            return themeName;
        }
    }

    private static final int DEFAULT_ACCENT = 0xFF7B62AA;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    public final Setting<Mode> mode = sgGeneral.add(new EnumSetting.Builder<Mode>()
        .name("mode")
        .description("GUI theme mode.")
        .defaultValue(Mode.RaraGui)
        .onChanged(m -> {
            if (isActive()) mc.execute(this::apply);
        })
        .build()
    );

    public final Setting<SettingColor> accent = sgGeneral.add(new ColorSetting.Builder()
        .name("accent")
        .description("Accent color of RARA GUI.")
        .defaultValue(new SettingColor(123, 98, 170, 255))
        .onChanged(c -> {
            GuiTheme current = GuiThemes.get();
            if (current instanceof RaraGuiTheme rara) {
                rara.applyPalette();
            }
        })
        .build()
    );

    private final Setting<Boolean> addonPages = sgGeneral.add(new BoolSetting.Builder()
        .name("addon-pages")
        .description("Filters the module screen by addon.")
        .defaultValue(false)
        .build()
    );

    private final Setting<String> previousTheme = sgGeneral.add(new StringSetting.Builder()
        .name("previous-theme")
        .description("Theme to restore when disabled.")
        .defaultValue("")
        .visible(() -> false)
        .build()
    );

    public ClickGuiPlus() {
        super(GriefKit.RARASAN1115, "click-gui+", "Custom RARA module screen and GUI theme.");
    }

    public static int accentColor() {
        ClickGuiPlus module = Modules.get().get(ClickGuiPlus.class);
        return module == null ? DEFAULT_ACCENT : (module.accent.get().getPacked() | 0xFF000000);
    }

    public boolean usesAddonPages() {
        return addonPages.get();
    }

    @Override
    public void onActivate() {
        mc.execute(this::apply);
    }

    @Override
    public void onDeactivate() {
        mc.execute(() -> {
            if (mc.currentScreen instanceof RaraGuiScreen) mc.setScreen(null);
            restore();
        });
    }

    @EventHandler
    private void onOpenScreen(OpenScreenEvent event) {
        if (mode.get() != Mode.RaraGui || !(event.screen instanceof ModulesScreen)) return;
        event.cancel();
        mc.execute(() -> mc.setScreen(new RaraGuiScreen()));
    }

    private void apply() {
        String current = GuiThemes.get().name;
        String target = mode.get().themeName;
        if (!current.equals(RaraGuiTheme.NAME) && target.equals(RaraGuiTheme.NAME) && previousTheme.get().isEmpty()) {
            previousTheme.set(current);
        }
        GuiThemes.select(target);
        if (GuiThemes.get() instanceof RaraGuiTheme rara) {
            rara.applyPalette();
        }
    }

    private void restore() {
        if (GuiThemes.get().name.equals(RaraGuiTheme.NAME)) {
            GuiThemes.select(previousTheme.get().isEmpty() ? "Meteor" : previousTheme.get());
        }
        previousTheme.set("");
    }
}
