package com.griefkit.modules;

import com.griefkit.utils.rotation.Rotation;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;

/**
 * Ported from Yamipublic (SpinBot by Yami).
 *
 * <p>Spins the server-side rotation (yaw and/or pitch) while keeping the
 * camera still. The rotation is only applied to outgoing movement packets for
 * the current tick, so it stops as soon as the module is disabled or the
 * attack/use key is held, and the server is snapped back to the real camera
 * angles.</p>
 */
public class SpinBot extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    public enum YawMode {
        OFF,
        STATIC,
        ZERO,
        SPIN,
        JITTER
    }

    public enum PitchMode {
        OFF,
        STATIC,
        ZERO,
        UP,
        DOWN,
        JITTER
    }

    private final Setting<YawMode> yawMode = sgGeneral.add(new EnumSetting.Builder<YawMode>()
        .name("yaw")
        .description("The mode for the rotation yaw spin.")
        .defaultValue(YawMode.SPIN)
        .build());

    private final Setting<PitchMode> pitchMode = sgGeneral.add(new EnumSetting.Builder<PitchMode>()
        .name("pitch")
        .description("The mode for the rotation pitch spin.")
        .defaultValue(PitchMode.DOWN)
        .build());

    private final Setting<Double> yawAdd = sgGeneral.add(new DoubleSetting.Builder()
        .name("yaw-add")
        .description("The yaw to add during each rotation.")
        .defaultValue(20.0)
        .min(-180.0)
        .max(180.0)
        .sliderRange(-180.0, 180.0)
        .build());

    private final Setting<Double> customPitch = sgGeneral.add(new DoubleSetting.Builder()
        .name("custom-pitch")
        .description("The pitch to use in STATIC pitch mode.")
        .defaultValue(20.0)
        .min(-90.0)
        .max(90.0)
        .sliderRange(-90.0, 90.0)
        .build());

    private final Setting<Double> spinSpeed = sgGeneral.add(new DoubleSetting.Builder()
        .name("spin-speed")
        .description("The yaw speed to rotate.")
        .defaultValue(16.0)
        .min(1.0)
        .max(40.0)
        .sliderRange(1.0, 40.0)
        .build());

    private final Setting<Integer> flipTicks = sgGeneral.add(new IntSetting.Builder()
        .name("flip-ticks")
        .description("The number of ticks to wait between jitter.")
        .defaultValue(2)
        .min(2)
        .max(20)
        .sliderRange(2, 20)
        .build());

    private float startYaw;
    private float startPitch;
    private float lastYaw;
    private float lastPitch;
    private ClientPlayerEntity lastPlayer;
    private boolean previousMoveFix;

    public SpinBot() {
        super(Categories.Player, "spin-bot",
            "Makes it harder to accurately aim at the player. Spins your server-side rotation while keeping your camera still.");
    }

    @Override
    public void onActivate() {
        previousMoveFix = Rotation.moveFix;
        Rotation.moveFix = true;
        Rotation.rotation = false;
        lastPlayer = null;
        resetState();
    }

    @Override
    public void onDeactivate() {
        // Stop the silent rotation immediately. The next movement packet will
        // carry the real camera angles again, snapping the server back.
        Rotation.rotation = false;
        Rotation.moveFix = previousMoveFix;
        lastPlayer = null;
    }

    private void resetState() {
        lastYaw = 0.0f;
        lastPitch = 0.0f;
        if (mc.player != null) {
            startYaw = mc.player.getYaw();
            startPitch = mc.player.getPitch();
            lastPlayer = mc.player;
        }
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        // Re-capture the starting angles after a respawn / world change.
        if (mc.player != lastPlayer) {
            resetState();
        }

        // Stop rotating while attacking or using an item, like Yamipublic.
        if (mc.options.attackKey.isPressed() || mc.options.useKey.isPressed()) {
            return;
        }

        float yaw = switch (yawMode.get()) {
            case STATIC -> mc.player.getYaw() + yawAdd.get().floatValue();
            case ZERO -> startYaw;
            case SPIN -> {
                float next = lastYaw + spinSpeed.get().floatValue();
                if (next > 360.0f) next -= 360.0f;
                yield next;
            }
            case JITTER -> {
                int n = mc.player.age % flipTicks.get();
                yield mc.player.getYaw() + (n == 0 ? yawAdd.get().floatValue() : -yawAdd.get().floatValue());
            }
            case OFF -> mc.player.getYaw();
        };
        lastYaw = yaw;

        float pitch = switch (pitchMode.get()) {
            case STATIC -> customPitch.get().floatValue();
            case ZERO -> startPitch;
            case UP -> -90.0f;
            case DOWN -> 90.0f;
            case JITTER -> {
                float next = lastPitch + 30.0f;
                if (next > 90.0f) yield -90.0f;
                if (next < -90.0f) yield 90.0f;
                yield next;
            }
            case OFF -> mc.player.getPitch();
        };
        lastPitch = pitch;

        Rotation.targetYaw = MathHelper.wrapDegrees(yaw);
        Rotation.targetPitch = MathHelper.clamp(pitch, -90.0f, 90.0f);
        Rotation.rotation = true;
    }
}
