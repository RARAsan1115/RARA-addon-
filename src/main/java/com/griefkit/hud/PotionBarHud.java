package com.griefkit.hud;

import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringListSetting;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Rounded pill duration bars for active potion effects.
 *
 * <p>Each effect gets a colored pill whose remaining duration is shown as the
 * filled portion, with the remainder in a darker shade and the duration text
 * (for example {@code 14.7}) centered inside. The initial duration is tracked
 * per effect so the bar shrinks smoothly; re-applying an effect refreshes it.</p>
 */
public class PotionBarHud extends HudElement {
    public static final HudGroup GROUP = new HudGroup("RARA HUD");
    public static final HudElementInfo<PotionBarHud> INFO = new HudElementInfo<>(
        GROUP,
        "potion-bars",
        "Shows active potion effects as rounded duration bars with effect colors.",
        PotionBarHud::new
    );

    public enum SortMode {
        DURATION,
        NAME,
        AMPLIFIER
    }

    public enum ColorMode {
        EFFECT,
        VANILLA,
        CUSTOM
    }

    public enum NamePosition {
        ABOVE,
        LEFT
    }

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgColors = settings.createGroup("Colors");
    private final SettingGroup sgText = settings.createGroup("Text");

    private final Setting<Integer> barWidth = sgGeneral.add(new IntSetting.Builder()
        .name("bar-width")
        .description("Width of each pill bar in pixels.")
        .defaultValue(110)
        .min(40)
        .max(400)
        .sliderRange(60, 240)
        .build()
    );

    private final Setting<Integer> barHeight = sgGeneral.add(new IntSetting.Builder()
        .name("bar-height")
        .description("Height of each pill bar in pixels.")
        .defaultValue(14)
        .min(6)
        .max(40)
        .sliderRange(8, 24)
        .build()
    );

    private final Setting<Integer> spacing = sgGeneral.add(new IntSetting.Builder()
        .name("spacing")
        .description("Vertical gap between effects in pixels.")
        .defaultValue(4)
        .min(0)
        .max(30)
        .sliderRange(0, 16)
        .build()
    );

    private final Setting<Double> scale = sgGeneral.add(new DoubleSetting.Builder()
        .name("scale")
        .description("Overall scale of the HUD element.")
        .defaultValue(1.0)
        .min(0.5)
        .max(3.0)
        .sliderRange(0.5, 2.0)
        .decimalPlaces(2)
        .build()
    );

    private final Setting<Integer> padding = sgGeneral.add(new IntSetting.Builder()
        .name("padding")
        .description("Padding around the bars when the background is enabled.")
        .defaultValue(4)
        .min(0)
        .max(30)
        .sliderRange(0, 16)
        .build()
    );

    private final Setting<Boolean> background = sgGeneral.add(new BoolSetting.Builder()
        .name("background")
        .description("Draw a background box behind all bars.")
        .defaultValue(false)
        .build()
    );

    private final Setting<SettingColor> backgroundColor = sgGeneral.add(new ColorSetting.Builder()
        .name("background-color")
        .description("Background box color.")
        .defaultValue(new SettingColor(0, 0, 0, 100))
        .visible(background::get)
        .build()
    );

    private final Setting<Boolean> showName = sgGeneral.add(new BoolSetting.Builder()
        .name("show-name")
        .description("Show the effect name.")
        .defaultValue(true)
        .build()
    );

    private final Setting<NamePosition> namePosition = sgGeneral.add(new EnumSetting.Builder<NamePosition>()
        .name("name-position")
        .description("Draw the effect name above the bar or to its left.")
        .defaultValue(NamePosition.ABOVE)
        .visible(showName::get)
        .build()
    );

    private final Setting<Boolean> showAmplifier = sgGeneral.add(new BoolSetting.Builder()
        .name("show-amplifier")
        .description("Append the effect level (I, II, ...) to the name.")
        .defaultValue(true)
        .visible(showName::get)
        .build()
    );

    private final Setting<Boolean> showAmbient = sgGeneral.add(new BoolSetting.Builder()
        .name("show-ambient")
        .description("Show ambient effects such as beacon effects.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> showInfinite = sgGeneral.add(new BoolSetting.Builder()
        .name("show-infinite")
        .description("Show effects with an infinite duration.")
        .defaultValue(true)
        .build()
    );

    private final Setting<List<String>> blacklistEffects = sgGeneral.add(new StringListSetting.Builder()
        .name("blacklist-effects")
        .description("Effect IDs that are never shown (for example speed or minecraft:speed). Both plain and namespaced IDs are accepted.")
        .defaultValue(List.of())
        .build()
    );

    private final Setting<Integer> durationDecimals = sgGeneral.add(new IntSetting.Builder()
        .name("duration-decimals")
        .description("Number of decimal places for the duration in seconds.")
        .defaultValue(1)
        .min(0)
        .max(3)
        .sliderRange(0, 2)
        .build()
    );

    private final Setting<String> infiniteText = sgGeneral.add(new StringSetting.Builder()
        .name("infinite-text")
        .description("Text shown inside bars for infinite effects.")
        .defaultValue("**:**")
        .visible(showInfinite::get)
        .build()
    );

    private final Setting<SortMode> sort = sgGeneral.add(new EnumSetting.Builder<SortMode>()
        .name("sort")
        .description("How to order the effect bars.")
        .defaultValue(SortMode.DURATION)
        .build()
    );

    // Colors
    private final Setting<ColorMode> colorMode = sgColors.add(new EnumSetting.Builder<ColorMode>()
        .name("color-mode")
        .description("Effect: vivid per-effect palette. Vanilla: effect's potion color. Custom: one custom color.")
        .defaultValue(ColorMode.EFFECT)
        .build()
    );

    private final Setting<SettingColor> strengthColor = sgColors.add(new ColorSetting.Builder()
        .name("strength-color")
        .description("Bar color used for Strength in Effect color mode.")
        .defaultValue(new SettingColor(255, 200, 40, 255))
        .visible(() -> colorMode.get() == ColorMode.EFFECT)
        .build()
    );

    private final Setting<SettingColor> turtleMasterColor = sgColors.add(new ColorSetting.Builder()
        .name("turtle-master-color")
        .description("Bar color used for Resistance/Turtle Master in Effect color mode.")
        .defaultValue(new SettingColor(70, 150, 255, 255))
        .visible(() -> colorMode.get() == ColorMode.EFFECT)
        .build()
    );

    private final Setting<SettingColor> customColor = sgColors.add(new ColorSetting.Builder()
        .name("custom-color")
        .description("Bar color used when color mode is Custom.")
        .defaultValue(new SettingColor(180, 90, 255, 255))
        .visible(() -> colorMode.get() == ColorMode.CUSTOM)
        .build()
    );

    private final Setting<Double> barOpacity = sgColors.add(new DoubleSetting.Builder()
        .name("bar-opacity")
        .description("Opacity of the filled bar and darker remainder.")
        .defaultValue(0.9)
        .min(0.1)
        .max(1.0)
        .sliderRange(0.1, 1.0)
        .decimalPlaces(2)
        .build()
    );

    private final Setting<Double> remainderDarkness = sgColors.add(new DoubleSetting.Builder()
        .name("remainder-darkness")
        .description("How dark the unfilled remainder of each pill is.")
        .defaultValue(0.35)
        .min(0.0)
        .max(0.9)
        .sliderRange(0.0, 0.8)
        .decimalPlaces(2)
        .build()
    );

    private final Setting<Boolean> nameInEffectColor = sgColors.add(new BoolSetting.Builder()
        .name("name-in-effect-color")
        .description("Color the effect name with the same color as its bar.")
        .defaultValue(true)
        .visible(showName::get)
        .build()
    );

    private final Setting<SettingColor> nameColor = sgColors.add(new ColorSetting.Builder()
        .name("name-color")
        .description("Effect name color when not using the effect color.")
        .defaultValue(new SettingColor(255, 255, 255, 255))
        .visible(() -> showName.get() && !nameInEffectColor.get())
        .build()
    );

    private final Setting<SettingColor> durationColor = sgColors.add(new ColorSetting.Builder()
        .name("duration-color")
        .description("Color of the centered duration text.")
        .defaultValue(new SettingColor(255, 255, 255, 255))
        .build()
    );

    // Text
    private final Setting<Double> textScale = sgText.add(new DoubleSetting.Builder()
        .name("text-scale")
        .description("Scale of the effect name and duration text.")
        .defaultValue(1.0)
        .min(0.5)
        .max(2.0)
        .sliderRange(0.5, 1.5)
        .decimalPlaces(2)
        .build()
    );

    private final Setting<Boolean> textShadow = sgText.add(new BoolSetting.Builder()
        .name("text-shadow")
        .description("Draw effect name and duration with a shadow.")
        .defaultValue(true)
        .build()
    );

    private final Map<RegistryEntry<StatusEffect>, DurationState> trackedDurations = new HashMap<>();

    public PotionBarHud() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        List<EffectView> views = buildViews();

        if (views.isEmpty() && isInEditor()) {
            views = previewViews();
        }

        if (views.isEmpty()) {
            setSize(0, 0);
            return;
        }

        double s = scale.get();
        double pad = padding.get() * s;
        double barW = barWidth.get() * s;
        double barH = barHeight.get() * s;
        double gap = spacing.get() * s;
        double textScaleAbs = textScale.get() * s;
        boolean shadow = textShadow.get();
        double textH = renderer.textHeight(shadow, textScaleAbs);

        boolean names = showName.get();
        NamePosition pos = namePosition.get();
        boolean nameAbove = names && pos == NamePosition.ABOVE;

        double maxNameW = 0.0;
        if (names) {
            for (EffectView view : views) {
                maxNameW = Math.max(maxNameW, renderer.textWidth(view.name(), shadow, textScaleAbs));
            }
        }

        double nameLineH = nameAbove ? textH + 2.0 * s : 0.0;
        double nameColW = names && pos == NamePosition.LEFT && maxNameW > 0.0 ? maxNameW + 6.0 * s : 0.0;
        double contentW = nameAbove
            ? Math.max(barW, maxNameW)
            : nameColW + barW;
        double rowH = nameAbove ? nameLineH + barH : barH;
        double width = contentW + pad * 2.0;
        double height = pad * 2.0 + views.size() * rowH + Math.max(0, views.size() - 1) * gap;
        setSize(width, height);

        if (background.get()) {
            renderer.quad(x, y, width, height, copy(backgroundColor.get()));
        }

        double contentX = x + pad;
        double rowY = y + pad;
        double durationOpacity = barOpacity.get();
        double darkness = remainderDarkness.get();

        for (EffectView view : views) {
            Color base = view.color();
            Color fill = withOpacity(base, durationOpacity);
            Color remainder = darker(base, darkness, durationOpacity);

            double barX = nameAbove
                ? contentX + (contentW - barW) / 2.0
                : contentX + nameColW;
            double barY = rowY + (nameAbove ? nameLineH : 0.0);

            drawPill(renderer, barX, barY, barW, barH, remainder);

            double fillW = barW * view.fraction();
            if (fillW > 0.01) {
                double pillW = Math.min(barW, Math.max(barH, fillW));
                drawPill(renderer, barX, barY, pillW, barH, fill);
            }

            if (names) {
                Color nameCol = nameInEffectColor.get() ? opaque(base) : copy(nameColor.get());
                if (nameAbove) {
                    renderer.text(view.name(), contentX, rowY, nameCol, shadow, textScaleAbs);
                } else {
                    double nameY = rowY + (barH - textH) / 2.0;
                    renderer.text(view.name(), contentX, nameY, nameCol, shadow, textScaleAbs);
                }
            }

            double durW = renderer.textWidth(view.durationText(), shadow, textScaleAbs);
            double durX = barX + (barW - durW) / 2.0;
            double durY = barY + (barH - textH) / 2.0;
            renderer.text(view.durationText(), durX, durY, copy(durationColor.get()), shadow, textScaleAbs);

            rowY += rowH + gap;
        }
    }

    private List<EffectView> buildViews() {
        List<EffectView> views = new ArrayList<>();
        if (mc.player == null) {
            trackedDurations.clear();
            return views;
        }

        Collection<StatusEffectInstance> active = mc.player.getStatusEffects();
        Set<RegistryEntry<StatusEffect>> activeTypes = new HashSet<>();
        for (StatusEffectInstance instance : active) {
            if (!isBlacklisted(instance.getEffectType())) activeTypes.add(instance.getEffectType());
        }
        trackedDurations.keySet().retainAll(activeTypes);

        int decimals = Math.max(0, Math.min(3, durationDecimals.get()));
        String durationFormat = "%." + decimals + "f";

        for (StatusEffectInstance instance : active) {
            RegistryEntry<StatusEffect> type = instance.getEffectType();
            if (isBlacklisted(type)) continue;
            if (instance.isAmbient() && !showAmbient.get()) continue;
            if (instance.isInfinite() && !showInfinite.get()) continue;

            StatusEffect effect = type.value();
            int duration = instance.getDuration();
            int max = Math.max(duration, 1);

            if (!instance.isInfinite()) {
                DurationState previous = trackedDurations.get(type);
                // Reset the bar when the effect is newly applied, refreshed with
                // more time, or replaced by a stronger/weaker amplifier.
                if (previous == null
                    || duration > previous.maxTicks()
                    || instance.getAmplifier() != previous.amplifier()) {
                    max = Math.max(duration, 1);
                    trackedDurations.put(type, new DurationState(max, instance.getAmplifier()));
                } else {
                    max = Math.max(previous.maxTicks(), 1);
                }
            }

            double fraction = instance.isInfinite()
                ? 1.0
                : clamp(duration / (double) max, 0.0, 1.0);

            String name = effect.getName().getString();
            if (name.isEmpty()) name = effectKey(type);
            if (showAmplifier.get() && instance.getAmplifier() > 0) {
                name = name + " " + roman(instance.getAmplifier() + 1);
            }

            String durationText = instance.isInfinite()
                ? infiniteText.get()
                : String.format(Locale.ROOT, durationFormat, Math.max(0, duration) / 20.0);

            Color color = effectColor(type, effect);
            int sortDuration = instance.isInfinite() ? Integer.MAX_VALUE : Math.max(0, duration);

            views.add(new EffectView(name, durationText, fraction, color, sortDuration, instance.getAmplifier()));
        }

        sortViews(views);
        return views;
    }

    private List<EffectView> previewViews() {
        List<EffectView> views = new ArrayList<>();
        Color yellow = colorMode.get() == ColorMode.CUSTOM
            ? copy(customColor.get())
            : copy(strengthColor.get());
        Color blue = colorMode.get() == ColorMode.CUSTOM
            ? copy(customColor.get())
            : copy(turtleMasterColor.get());

        if (!isBlacklistedKey("strength")) {
            views.add(new EffectView("Strength", formatPreviewDuration(14.7), 0.73, yellow, 294, 0));
        }
        if (!isBlacklistedKey("turtle_master")) {
            views.add(new EffectView("Turtle Master", formatPreviewDuration(5.2), 0.37, blue, 104, 0));
        }
        sortViews(views);
        return views;
    }

    private boolean isBlacklisted(RegistryEntry<StatusEffect> type) {
        return isBlacklistedKey(type.getIdAsString());
    }

    private boolean isBlacklistedKey(String id) {
        String full = id.toLowerCase(Locale.ROOT);
        int colon = full.indexOf(':');
        String key = colon >= 0 ? full.substring(colon + 1) : full;

        for (String raw : blacklistEffects.get()) {
            if (raw == null) continue;
            String entry = raw.trim().toLowerCase(Locale.ROOT);
            if (entry.isEmpty()) continue;
            if (entry.indexOf(':') >= 0) {
                if (entry.equals(full)) return true;
            } else if (entry.equals(key)) {
                return true;
            }
        }
        return false;
    }

    private String formatPreviewDuration(double seconds) {
        int decimals = Math.max(0, Math.min(3, durationDecimals.get()));
        return String.format(Locale.ROOT, "%." + decimals + "f", seconds);
    }

    private void sortViews(List<EffectView> views) {
        switch (sort.get()) {
            case DURATION -> views.sort(Comparator.comparingInt(EffectView::durationTicks));
            case NAME -> views.sort(Comparator.comparing(EffectView::name, String.CASE_INSENSITIVE_ORDER));
            case AMPLIFIER -> views.sort(
                Comparator.comparingInt((EffectView view) -> -view.amplifier())
                    .thenComparing(view -> view.name(), String.CASE_INSENSITIVE_ORDER)
            );
        }
    }

    private Color effectColor(RegistryEntry<StatusEffect> type, StatusEffect effect) {
        return switch (colorMode.get()) {
            case CUSTOM -> copy(customColor.get());
            case VANILLA -> fromRgb(effect.getColor());
            case EFFECT -> paletteColor(type, effect);
        };
    }

    private Color paletteColor(RegistryEntry<StatusEffect> type, StatusEffect effect) {
        String key = effectKey(type);

        if (key.equals("strength")) return copy(strengthColor.get());
        if (key.equals("turtle_master") || key.equals("resistance")) return copy(turtleMasterColor.get());

        return switch (key) {
            case "speed" -> rgb(120, 200, 255);
            case "slowness" -> rgb(110, 140, 200);
            case "haste" -> rgb(255, 205, 80);
            case "mining_fatigue" -> rgb(110, 110, 120);
            case "jump_boost" -> rgb(150, 255, 140);
            case "nausea" -> rgb(170, 90, 190);
            case "regeneration" -> rgb(255, 120, 160);
            case "instant_health" -> rgb(255, 120, 160);
            case "instant_damage" -> rgb(180, 60, 80);
            case "fire_resistance" -> rgb(255, 145, 50);
            case "water_breathing" -> rgb(80, 170, 255);
            case "invisibility" -> rgb(200, 200, 220);
            case "blindness" -> rgb(120, 120, 130);
            case "night_vision" -> rgb(100, 120, 255);
            case "hunger" -> rgb(180, 150, 70);
            case "weakness" -> rgb(150, 150, 150);
            case "poison" -> rgb(100, 210, 90);
            case "wither" -> rgb(90, 90, 90);
            case "health_boost" -> rgb(255, 100, 120);
            case "absorption" -> rgb(255, 215, 100);
            case "saturation" -> rgb(255, 130, 80);
            case "glowing" -> rgb(120, 240, 240);
            case "levitation" -> rgb(200, 130, 255);
            case "luck" -> rgb(120, 255, 120);
            case "unluck" -> rgb(170, 110, 90);
            case "slow_falling" -> rgb(200, 220, 230);
            case "conduit_power" -> rgb(80, 220, 220);
            case "dolphins_grace" -> rgb(100, 200, 255);
            case "bad_omen" -> rgb(180, 60, 60);
            case "hero_of_the_village" -> rgb(100, 220, 100);
            case "darkness" -> rgb(90, 60, 140);
            case "trial_omen" -> rgb(80, 160, 200);
            case "raid_omen" -> rgb(200, 90, 90);
            case "wind_charged" -> rgb(160, 220, 255);
            case "weaving" -> rgb(120, 200, 130);
            case "oozing" -> rgb(120, 220, 90);
            case "infested" -> rgb(170, 190, 90);
            case "breath_of_the_nautilus" -> rgb(80, 180, 220);
            default -> fromRgb(effect.getColor());
        };
    }

    private static String effectKey(RegistryEntry<StatusEffect> type) {
        String id = type.getIdAsString();
        int colon = id.indexOf(':');
        return colon >= 0 ? id.substring(colon + 1) : id;
    }

    private static String roman(int number) {
        return switch (number) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> String.valueOf(number);
        };
    }

    private static void drawPill(HudRenderer renderer, double x, double y, double width, double height, Color color) {
        if (width <= 0.0 || height <= 0.0) return;

        double radius = Math.min(width, height) / 2.0;
        double centerY = y + height / 2.0;

        if (width > 2.0 * radius) {
            renderer.quad(x + radius, y, width - 2.0 * radius, height, color);
        }

        drawHalfDisc(renderer, x + radius, centerY, radius, true, color);
        drawHalfDisc(renderer, x + width - radius, centerY, radius, false, color);
    }

    private static void drawHalfDisc(HudRenderer renderer, double cx, double cy, double radius, boolean left, Color color) {
        if (radius <= 0.0) return;

        int segments = 16;
        double start = left ? Math.PI / 2.0 : -Math.PI / 2.0;
        double end = left ? Math.PI * 1.5 : Math.PI / 2.0;

        for (int i = 0; i < segments; i++) {
            double a0 = start + (end - start) * i / segments;
            double a1 = start + (end - start) * (i + 1) / segments;
            renderer.triangle(
                cx, cy,
                cx + Math.cos(a0) * radius, cy + Math.sin(a0) * radius,
                cx + Math.cos(a1) * radius, cy + Math.sin(a1) * radius,
                color
            );
        }
    }

    private static Color copy(SettingColor color) {
        return new Color(color.r, color.g, color.b, color.a);
    }

    private static Color opaque(Color color) {
        return new Color(color.r, color.g, color.b, 255);
    }

    private static Color withOpacity(Color color, double opacity) {
        int alpha = (int) Math.round(color.a * clamp(opacity, 0.0, 1.0));
        return new Color(color.r, color.g, color.b, alpha);
    }

    private static Color darker(Color color, double darkness, double opacity) {
        double factor = 1.0 - clamp(darkness, 0.0, 0.95);
        int alpha = (int) Math.round(color.a * clamp(opacity, 0.0, 1.0));
        return new Color(
            (int) Math.round(color.r * factor),
            (int) Math.round(color.g * factor),
            (int) Math.round(color.b * factor),
            alpha
        );
    }

    private static Color rgb(int r, int g, int b) {
        return new Color(r, g, b, 255);
    }

    private static Color fromRgb(int rgb) {
        return new Color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, 255);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private record DurationState(int maxTicks, int amplifier) {
    }

    private record EffectView(
        String name,
        String durationText,
        double fraction,
        Color color,
        int durationTicks,
        int amplifier
    ) {
    }
}
