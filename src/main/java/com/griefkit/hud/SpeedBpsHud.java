package com.griefkit.hud;

import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.client.MinecraftClient;

import java.util.Locale;

/**
 * Speed HUD that reports horizontal movement in blocks per second, e.g. 12.0b/s.
 */
public class SpeedBpsHud extends HudElement {
    public static final HudGroup GROUP = BetterTabHud.GROUP;
    public static final HudElementInfo<SpeedBpsHud> INFO = new HudElementInfo<>(
        GROUP,
        "speed-bps",
        "Speed-bps",
        "Shows your horizontal movement speed in blocks per second (e.g. 12.0b/s).",
        SpeedBpsHud::new
    );

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final double SMOOTHING = 0.35;
    private static final double TELEPORT_DISTANCE = 30.0; // blocks per tick

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> decimals = sgGeneral.add(new IntSetting.Builder()
        .name("decimals")
        .description("Number of decimal places.")
        .defaultValue(1)
        .min(0)
        .max(2)
        .sliderRange(0, 2)
        .build()
    );

    private final Setting<SettingColor> color = sgGeneral.add(new ColorSetting.Builder()
        .name("color")
        .description("Text color.")
        .defaultValue(new SettingColor(255, 255, 255, 255))
        .build()
    );

    private final Setting<Boolean> shadow = sgGeneral.add(new BoolSetting.Builder()
        .name("shadow")
        .description("Renders a shadow behind the text.")
        .defaultValue(true)
        .build()
    );

    private boolean hasLast;
    private double lastX;
    private double lastZ;
    private double smoothedBps;

    public SpeedBpsHud() {
        super(INFO);
    }

    @Override
    public void tick(HudRenderer renderer) {
        if (mc.player == null || mc.world == null) {
            hasLast = false;
            smoothedBps = 0.0;
            return;
        }

        double x = mc.player.getX();
        double z = mc.player.getZ();
        if (!hasLast) {
            lastX = x;
            lastZ = z;
            hasLast = true;
            return;
        }

        double dx = x - lastX;
        double dz = z - lastZ;
        lastX = x;
        lastZ = z;

        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance > TELEPORT_DISTANCE) {
            // Teleport, dimension change or server position correction: restart sampling.
            smoothedBps = 0.0;
            return;
        }

        double instantaneous = distance * 20.0;
        smoothedBps += (instantaneous - smoothedBps) * SMOOTHING;
        if (Math.abs(smoothedBps) < 0.005) smoothedBps = 0.0;
    }

    @Override
    public void render(HudRenderer renderer) {
        double bps;
        if (mc.player == null || mc.world == null) {
            bps = isInEditor() ? 12.0 : 0.0;
        } else {
            bps = smoothedBps;
        }

        int places = Math.max(0, Math.min(2, decimals.get()));
        String text = String.format(Locale.ROOT, "%." + places + "fb/s", bps);
        boolean sh = shadow.get();
        SettingColor c = color.get();
        Color textColor = new Color(c.r, c.g, c.b, c.a);

        double width = renderer.textWidth(text, sh, 1.0);
        double height = renderer.textHeight(sh, 1.0);
        setSize(width, height);
        renderer.text(text, x, y, textColor, sh, 1.0);
    }
}
