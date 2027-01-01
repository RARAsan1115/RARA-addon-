package com.griefkit.modules;

import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Draws expanding, glowing rings on the ground at the point where the player
 * jumped, like ripples spreading across water.
 */
public class JumpRipple extends Module {
    private static final double GROUND_OFFSET = 0.03;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<SettingColor> color = sgGeneral.add(new ColorSetting.Builder()
        .name("color")
        .description("Colour of the jump ripples.")
        .defaultValue(new SettingColor(120, 220, 255, 220))
        .build()
    );

    private final Setting<Integer> rings = sgGeneral.add(new IntSetting.Builder()
        .name("rings")
        .description("Number of ripple rings spawned per jump.")
        .defaultValue(3)
        .min(1).max(6)
        .build()
    );

    private final Setting<Double> lifetime = sgGeneral.add(new DoubleSetting.Builder()
        .name("lifetime")
        .description("How long each ripple lives in seconds.")
        .defaultValue(0.85)
        .min(0.15).max(3.0)
        .sliderRange(0.2, 2.0)
        .build()
    );

    private final Setting<Double> startRadius = sgGeneral.add(new DoubleSetting.Builder()
        .name("start-radius")
        .description("Initial radius of a ripple in blocks.")
        .defaultValue(0.25)
        .min(0.0).max(2.0)
        .sliderRange(0.0, 1.0)
        .build()
    );

    private final Setting<Double> maxRadius = sgGeneral.add(new DoubleSetting.Builder()
        .name("max-radius")
        .description("Final radius of a ripple in blocks.")
        .defaultValue(2.8)
        .min(0.5).max(10.0)
        .sliderRange(0.5, 6.0)
        .build()
    );

    private final Setting<Double> ringWidth = sgGeneral.add(new DoubleSetting.Builder()
        .name("ring-width")
        .description("Thickness of the bright core of each ripple ring.")
        .defaultValue(0.075)
        .min(0.01).max(0.5)
        .sliderRange(0.02, 0.2)
        .build()
    );

    private final Setting<Integer> segments = sgGeneral.add(new IntSetting.Builder()
        .name("segments")
        .description("Polygon segments per ripple ring (higher is smoother).")
        .defaultValue(40)
        .min(12).max(96)
        .sliderRange(16, 64)
        .build()
    );

    private final List<Ripple> ripples = new ArrayList<>();

    private ClientWorld lastWorld;
    private Vec3d lastGroundPos;
    private boolean wasOnGround;

    public JumpRipple() {
        super(Categories.Render, "jump-ripple",
            "Shows glowing water-like ripple rings at your feet when you jump.");
    }

    @Override
    public void onActivate() {
        resetState();
        ripples.clear();
    }

    @Override
    public void onDeactivate() {
        resetState();
        ripples.clear();
    }

    private void resetState() {
        lastWorld = null;
        lastGroundPos = null;
        wasOnGround = false;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.player == null || mc.world == null) {
            resetState();
            return;
        }

        if (mc.world != lastWorld) {
            lastWorld = mc.world;
            lastGroundPos = null;
            wasOnGround = false;
        }

        ClientPlayerEntity player = mc.player;
        Vec3d pos = new Vec3d(player.getX(), player.getY(), player.getZ());
        boolean onGround = player.isOnGround();

        if (wasOnGround && !onGround
            && player.getVelocity().y > 0.05
            && !player.getAbilities().flying
            && !player.isTouchingWater()
            && !player.hasVehicle()
            && lastGroundPos != null
            && lastGroundPos.squaredDistanceTo(pos) < 16.0) {
            spawnRipple(new Vec3d(lastGroundPos.x, lastGroundPos.y + GROUND_OFFSET, lastGroundPos.z));
        }

        wasOnGround = onGround;
        if (onGround) lastGroundPos = pos;
    }

    private void spawnRipple(Vec3d pos) {
        long now = System.currentTimeMillis();
        int count = rings.get();
        for (int i = 0; i < count; i++) {
            ripples.add(new Ripple(pos, now, i));
        }
        // Safety cap for rapid jumping.
        while (ripples.size() > 96) ripples.remove(0);
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        if (ripples.isEmpty()) return;

        long now = System.currentTimeMillis();
        double lifeMs = lifetime.get() * 1000.0;
        double maxR = maxRadius.get();
        double startR = Math.min(startRadius.get(), maxR);
        int segs = segments.get();
        SettingColor base = color.get();

        Iterator<Ripple> it = ripples.iterator();
        while (it.hasNext()) {
            Ripple ripple = it.next();

            // Later waves trail slightly behind the first, like real ripples.
            double delayMs = ripple.wave * lifeMs * 0.11;
            double elapsed = now - ripple.startMs - delayMs;
            if (elapsed < 0.0) continue;
            if (elapsed >= lifeMs) {
                it.remove();
                continue;
            }

            double progress = elapsed / lifeMs;
            double eased = 1.0 - Math.pow(1.0 - progress, 3.0);
            double radius = startR + (maxR - startR) * eased;
            double fade = Math.pow(1.0 - progress, 1.6);
            // Outer waves are slightly fainter than the leading one.
            double waveFade = 1.0 / (1.0 + ripple.wave * 0.22);

            drawRing(event, ripple.pos, radius, segs, base, fade * waveFade);
        }
    }

    private void drawRing(Render3DEvent event, Vec3d center, double radius, int segments,
                          SettingColor base, double fade) {
        if (radius <= 0.0 || fade <= 0.001) return;
        double width = ringWidth.get();

        // Soft outer halo and a brighter thin core.
        drawBand(event, center, radius, segments, width * 2.6, base, fade * 0.24);
        drawBand(event, center, radius, segments, width, base, fade * 0.9);
    }

    private void drawBand(Render3DEvent event, Vec3d center, double radius, int segments,
                          double bandWidth, SettingColor base, double alphaScale) {
        double half = bandWidth * 0.5;
        double inner = Math.max(0.0, radius - half);
        double outer = radius + half;
        int alpha = (int) Math.round(Math.max(0.0, Math.min(1.0, alphaScale)) * base.a);
        if (alpha <= 0) return;

        Color edge = new Color(base.r, base.g, base.b, Math.round(alpha * 0.55f));
        Color core = new Color(base.r, base.g, base.b, alpha);
        double step = (Math.PI * 2.0) / segments;

        for (int i = 0; i < segments; i++) {
            double a0 = i * step;
            double a1 = (i + 1) * step;
            double c0 = Math.cos(a0), s0 = Math.sin(a0);
            double c1 = Math.cos(a1), s1 = Math.sin(a1);

            // Each segment is two quads: inner edge -> mid (core) and mid -> outer edge.
            double mid = radius;
            double x0i = center.x + c0 * inner, z0i = center.z + s0 * inner;
            double x1i = center.x + c1 * inner, z1i = center.z + s1 * inner;
            double x0m = center.x + c0 * mid, z0m = center.z + s0 * mid;
            double x1m = center.x + c1 * mid, z1m = center.z + s1 * mid;
            double x0o = center.x + c0 * outer, z0o = center.z + s0 * outer;
            double x1o = center.x + c1 * outer, z1o = center.z + s1 * outer;
            double y = center.y;

            if (mid > inner) {
                event.renderer.quad(
                    x0i, y, z0i, x0m, y, z0m, x1m, y, z1m, x1i, y, z1i,
                    edge, core, core, edge
                );
            }
            event.renderer.quad(
                x0m, y, z0m, x0o, y, z0o, x1o, y, z1o, x1m, y, z1m,
                core, edge, edge, core
            );
        }
    }

    private static final class Ripple {
        final Vec3d pos;
        final long startMs;
        final int wave;

        Ripple(Vec3d pos, long startMs, int wave) {
            this.pos = pos;
            this.startMs = startMs;
            this.wave = wave;
        }
    }
}
