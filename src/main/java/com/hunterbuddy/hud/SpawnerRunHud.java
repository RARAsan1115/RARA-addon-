package com.hunterbuddy.hud;

import com.hunterbuddy.HunterBuddyAddon;
import com.hunterbuddy.hud.text.HudText;
import com.hunterbuddy.modules.SpawnerDetector;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;

/**
 * SpawnerRun — a compact status card for the spawner detector.
 *
 * <p>This is the AutoFarm-free port of HunterBuddy's SpawnerRun HUD. It shows the detector's
 * state and the session counters that the simplified {@link SpawnerDetector} maintains, so it
 * still has something useful to say without pulling in the farm automation.
 */
public class SpawnerRunHud extends HudElement {
    public static final HudElementInfo<SpawnerRunHud> INFO = new HudElementInfo<>(
        HunterBuddyAddon.HUD_GROUP, "SpawnerRun",
        "Spawner detector status: whether it is on, how many spawners it knows, and the session counters.",
        SpawnerRunHud::new);

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgColors = settings.createGroup("Colors");

    private final Setting<Boolean> onlyWhenActive = sgGeneral.add(new BoolSetting.Builder()
        .name("only-when-active")
        .description("Hide the card while the spawner detector is off.")
        .defaultValue(false)
        .build());

    private final Setting<Boolean> showHeader = sgGeneral.add(new BoolSetting.Builder()
        .name("show-header")
        .description("Show the SpawnerRun title line.")
        .defaultValue(true)
        .build());

    private final Setting<Boolean> showCounters = sgGeneral.add(new BoolSetting.Builder()
        .name("show-counters")
        .description("Show known spawners and the session counters.")
        .defaultValue(true)
        .build());

    private final Setting<Boolean> background = sgGeneral.add(new BoolSetting.Builder()
        .name("background")
        .description("Draw a translucent panel behind the text.")
        .defaultValue(true)
        .build());

    private final Setting<Boolean> shadow = sgGeneral.add(new BoolSetting.Builder()
        .name("shadow")
        .description("Draw text with a shadow.")
        .defaultValue(true)
        .build());

    private final Setting<Double> textScale = sgGeneral.add(new DoubleSetting.Builder()
        .name("text-scale")
        .description("Text size multiplier.")
        .defaultValue(1.0)
        .min(0.5)
        .sliderRange(0.5, 2.0)
        .build());

    private final Setting<Double> padding = sgGeneral.add(new DoubleSetting.Builder()
        .name("padding")
        .description("Space between the text and the panel edge.")
        .defaultValue(4.0)
        .min(0.0)
        .sliderRange(0.0, 12.0)
        .build());

    private final Setting<SettingColor> backgroundColor = sgColors.add(new ColorSetting.Builder()
        .name("background-color")
        .description("Panel colour.")
        .defaultValue(new SettingColor(0, 0, 0, 160))
        .visible(background::get)
        .build());

    private final Setting<SettingColor> activeColor = sgColors.add(new ColorSetting.Builder()
        .name("active-color")
        .description("Colour used while the detector is on.")
        .defaultValue(new SettingColor(90, 255, 140))
        .build());

    private final Setting<SettingColor> inactiveColor = sgColors.add(new ColorSetting.Builder()
        .name("inactive-color")
        .description("Colour used while the detector is off.")
        .defaultValue(new SettingColor(170, 170, 170))
        .build());

    private final Setting<SettingColor> textColor = sgColors.add(new ColorSetting.Builder()
        .name("text-color")
        .description("Colour of the counter lines.")
        .defaultValue(new SettingColor(235, 235, 235))
        .build());

    public SpawnerRunHud() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        SpawnerDetector detector = Modules.get().get(SpawnerDetector.class);
        boolean active = detector != null && detector.isActive();

        if (onlyWhenActive.get() && !active) {
            setSize(0.0, 0.0);
            return;
        }

        double scale = textScale.get();
        double lineHeight = HudText.textHeight(renderer, shadow.get(), scale);
        double gap = lineHeight * 0.15;

        String header = "SpawnerRun  " + (active ? "ON" : "OFF");
        String known = detector == null ? "Spawners: -" : "Spawners: " + detector.getKnownSpawnerCount();
        String rooms = detector == null ? "Rooms: -" : "Rooms: " + detector.getStatRoomsFarmed();
        String broken = detector == null ? "Spawners broken: -" : "Spawners broken: " + detector.getStatSpawnersBroken();
        String chests = detector == null ? "Chests: -" : "Chests: " + detector.getStatChestsBroken();
        String shulkers = detector == null ? "Shulkers: -" : "Shulkers: " + detector.getStatShulkersFound();

        double width = 0.0;
        if (showHeader.get()) width = Math.max(width, HudText.textWidth(renderer, header, shadow.get(), scale));
        if (showCounters.get()) {
            width = Math.max(width, HudText.textWidth(renderer, known, shadow.get(), scale));
            width = Math.max(width, HudText.textWidth(renderer, rooms, shadow.get(), scale));
            width = Math.max(width, HudText.textWidth(renderer, broken, shadow.get(), scale));
            width = Math.max(width, HudText.textWidth(renderer, chests, shadow.get(), scale));
            width = Math.max(width, HudText.textWidth(renderer, shulkers, shadow.get(), scale));
        }

        int lines = (showHeader.get() ? 1 : 0) + (showCounters.get() ? 5 : 0);
        double height = lines * lineHeight + Math.max(0, lines - 1) * gap;
        double pad = padding.get();

        setSize(width + pad * 2.0, height + pad * 2.0);

        if (background.get()) {
            renderer.quad(x, y, getWidth(), getHeight(), backgroundColor.get());
        }

        double tx = x + pad;
        double ty = y + pad;

        if (showHeader.get()) {
            Color color = active ? activeColor.get() : inactiveColor.get();
            HudText.text(renderer, header, tx, ty, color, shadow.get(), scale);
            ty += lineHeight + gap;
        }

        if (showCounters.get()) {
            Color color = textColor.get();
            for (String line : new String[]{known, rooms, broken, chests, shulkers}) {
                HudText.text(renderer, line, tx, ty, color, shadow.get(), scale);
                ty += lineHeight + gap;
            }
        }
    }
}
