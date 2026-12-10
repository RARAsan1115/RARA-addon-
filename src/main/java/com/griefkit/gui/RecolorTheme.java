package com.griefkit.gui;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.themes.meteor.MeteorGuiTheme;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.nbt.NbtCompound;

import java.lang.reflect.Field;

/**
 * Base class for the ported Stardust themes.
 *
 * <p>Instead of injecting into the {@link MeteorGuiTheme} constructor (which is
 * brittle across Meteor versions) this applies the palette directly to the
 * colour settings after the Meteor theme has been constructed. Theme names are
 * stored in a final field, so the same reflection trick used by
 * {@link RaraGuiTheme} is used to name the theme.</p>
 */
public abstract class RecolorTheme extends MeteorGuiTheme implements RecolorGuiTheme {
    protected RecolorTheme() {
        super();

        rename(getName());
        applyPalette();
    }

    @Override
    public GuiTheme fromTag(NbtCompound tag) {
        GuiTheme theme = super.fromTag(tag);
        applyPalette();
        return theme;
    }

    private void rename(String name) {
        try {
            Field field = GuiTheme.class.getDeclaredField("name");
            field.setAccessible(true);
            field.set(this, name);
        } catch (Throwable ignored) {
            // If reflection is unavailable the theme keeps the default name.
        }
    }

    private void applyPalette() {
        // General
        categoryIcons.set(getCategoryIcons());

        // Colours
        single("accent", getAccentColor());
        single("checkbox", getCheckboxColor());
        single("plus", getPlusColor());
        single("minus", getMinusColor());
        single("favorite", getFavoriteColor());

        // Text
        single("text", getTextColor());
        single("text-secondary-text", getTextSecondaryColor());
        single("text-highlight", getTextHighlightColor());
        single("title-text", getTitleTextColor());
        single("logged-in-text", getLoggedInColor());
        single("placeholder", getPlaceholderColor());

        // Background
        tri("background", getBackgroundColor());
        single("module-background", getModuleBackground());

        // Outline
        tri("outline", getOutlineColor());

        // Separator
        single("separator-text", getSeparatorText());
        single("separator-center", getSeparatorCenter());
        single("separator-edges", getSeparatorEdges());

        // Scrollbar
        tri("scrollbar", getScrollbarColor());

        // Slider
        tri("slider-handle", getSliderHandle());
        single("slider-left", getSliderLeft());
        single("slider-right", getSliderRight());

        // Starscript
        single("starscript-text", getStarscriptText());
        single("starscript-braces", getStarscriptBraces());
        single("starscript-parenthesis", getStarscriptParenthesis());
        single("starscript-dots", getStarscriptDots());
        single("starscript-commas", getStarscriptCommas());
        single("starscript-operators", getStarscriptOperators());
        single("starscript-strings", getStarscriptStrings());
        single("starscript-numbers", getStarscriptNumbers());
        single("starscript-keywords", getStarscriptKeywords());
        single("starscript-accessed-objects", getStarscriptAccessedObjects());
    }

    private void tri(String name, TriColorSetting colors) {
        single(name, colors.c1());
        single("hovered-" + name, colors.c2());
        single("pressed-" + name, colors.c3());
    }

    private void single(String name, SettingColor color) {
        Setting<?> setting = settings.get(name);

        // Meteor (0.5.x / 1.21.11) appends "-color" to colour setting names;
        // older builds used the bare name. Try both so the palette always lands.
        if (!(setting instanceof ColorSetting)) setting = settings.get(name + "-color");

        if (setting instanceof ColorSetting colorSetting) colorSetting.set(color);
    }
}
