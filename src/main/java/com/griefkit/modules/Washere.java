package com.griefkit.modules;

import com.griefkit.mixin.SignEditScreenAccessor;
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.gui.screen.ingame.HangingSignEditScreen;
import net.minecraft.client.gui.screen.ingame.SignEditScreen;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Washere extends Module {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final int MAX_LINE_CODEPOINTS = 384;

    private final SettingGroup sgLine1 = settings.createGroup("Line 1");
    private final SettingGroup sgLine2 = settings.createGroup("Line 2");
    private final SettingGroup sgLine3 = settings.createGroup("Line 3");
    private final SettingGroup sgLine4 = settings.createGroup("Line 4");

    private final Setting<LineMode> line1Mode = modeSetting(sgLine1, "mode");
    private final Setting<String> line1Custom = customSetting(sgLine1, line1Mode);
    private final Setting<LineMode> line2Mode = modeSetting(sgLine2, "mode");
    private final Setting<String> line2Custom = customSetting(sgLine2, line2Mode);
    private final Setting<LineMode> line3Mode = modeSetting(sgLine3, "mode");
    private final Setting<String> line3Custom = customSetting(sgLine3, line3Mode);
    private final Setting<LineMode> line4Mode = modeSetting(sgLine4, "mode");
    private final Setting<String> line4Custom = customSetting(sgLine4, line4Mode);

    public Washere() {
        super(Categories.World, "washere", "Prefills configured text in the sign editor.");
    }

    private Setting<LineMode> modeSetting(SettingGroup group, String name) {
        return group.add(new EnumSetting.Builder<LineMode>()
            .name(name)
            .description("Selects what to put on this sign line; None preserves its current text.")
            .defaultValue(LineMode.None)
            .build()
        );
    }

    private Setting<String> customSetting(SettingGroup group, Setting<LineMode> mode) {
        return group.add(new StringSetting.Builder()
            .name("custom-text")
            .description("Text to put on this line when Custom mode is selected.")
            .defaultValue("")
            .visible(() -> mode.get() == LineMode.Custom)
            .build()
        );
    }

    @EventHandler
    private void onOpenScreen(OpenScreenEvent event) {
        if (!(event.screen instanceof SignEditScreen) && !(event.screen instanceof HangingSignEditScreen)) return;

        String[] messages = ((SignEditScreenAccessor) event.screen).griefkit$getMessages();
        if (messages == null || messages.length < 4) return;

        applyLine(messages, 0, line1Mode.get(), line1Custom.get());
        applyLine(messages, 1, line2Mode.get(), line2Custom.get());
        applyLine(messages, 2, line3Mode.get(), line3Custom.get());
        applyLine(messages, 3, line4Mode.get(), line4Custom.get());
    }

    private void applyLine(String[] messages, int index, LineMode mode, String customText) {
        if (mode == LineMode.None) return;

        String value = switch (mode) {
            case MCID -> mc.getSession().getUsername();
            case Date -> LocalDate.now().format(DATE_FORMAT);
            case Custom -> customText;
            case None -> messages[index];
        };
        messages[index] = limit(value);
    }

    private String limit(String value) {
        if (value == null) return "";
        return value.codePoints().limit(MAX_LINE_CODEPOINTS)
            .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
            .toString();
    }

    private enum LineMode {
        None,
        MCID,
        Date,
        Custom
    }
}
