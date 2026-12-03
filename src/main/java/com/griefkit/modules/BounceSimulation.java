package com.griefkit.modules;

import com.griefkit.GriefKit;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;

public class BounceSimulation extends Module {
    private final Setting<Double> bounceVelocity = settings.getDefaultGroup().add(new DoubleSetting.Builder()
        .name("bounce-velocity")
        .description("Upward velocity applied when landing in an integrated singleplayer world.")
        .defaultValue(0.9)
        .range(0.2, 2.0)
        .sliderRange(0.2, 2.0)
        .build()
    );

    private final Setting<Integer> cooldown = settings.getDefaultGroup().add(new IntSetting.Builder()
        .name("cooldown")
        .description("Minimum ticks between bounce activations.")
        .defaultValue(8)
        .range(0, 40)
        .sliderRange(0, 20)
        .build()
    );

    private boolean wasOnGround;
    private int cooldownTicks;

    public BounceSimulation() {
        super(GriefKit.RARASAN1115, "BounceSimulation", "Applies a simple upward bounce on landing in singleplayer only.");
    }

    @Override
    public void onActivate() {
        wasOnGround = mc.player != null && mc.player.isOnGround();
        cooldownTicks = 0;
    }

    @Override
    public void onDeactivate() {
        wasOnGround = false;
        cooldownTicks = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || !mc.isInSingleplayer()) {
            wasOnGround = mc.player != null && mc.player.isOnGround();
            cooldownTicks = 0;
            return;
        }

        boolean onGround = mc.player.isOnGround();
        if (onGround && !wasOnGround && cooldownTicks == 0) {
            mc.player.setVelocity(mc.player.getVelocity().x, bounceVelocity.get(), mc.player.getVelocity().z);
            cooldownTicks = cooldown.get();
        }

        if (cooldownTicks > 0) cooldownTicks--;
        wasOnGround = onGround;
    }
}
