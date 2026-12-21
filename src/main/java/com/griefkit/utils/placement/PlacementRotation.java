package com.griefkit.utils.placement;

import com.griefkit.utils.rotation.Rotation;
import net.minecraft.util.math.MathHelper;

/**
 * Silent aim bridge for the OpenBep Printer placement solver.
 *
 * <p>Unlike OpenBep's rotation manager, RARA's Leaves-style {@link Rotation}
 * sends the look packet immediately with {@link Rotation#snapAt(float, float)}
 * and keeps the camera untouched. We additionally set the Leaves rotation flag
 * so the outgoing movement packet of the same tick (and every held tick) is
 * rewritten to the aim angles, which keeps the server-side look on target for
 * the configured rotation hold without ever moving the camera.</p>
 */
public final class PlacementRotation {
    private static boolean aiming;
    private static float aimYaw;
    private static float aimPitch;

    private PlacementRotation() {
    }

    public static void aim(float yaw, float pitch) {
        aiming = true;
        aimYaw = yaw;
        aimPitch = pitch;
        Rotation.snapAt(yaw, pitch);
        Rotation.targetYaw = yaw;
        Rotation.targetPitch = pitch;
        Rotation.rotation = true;
    }

    public static void keepAim() {
        if (!aiming) return;
        Rotation.targetYaw = aimYaw;
        Rotation.targetPitch = aimPitch;
        Rotation.rotation = true;
    }

    public static void release() {
        if (!aiming) return;
        aiming = false;
        Rotation.rotation = false;
        Rotation.snapBack();
    }

    public static boolean isAiming() {
        return aiming;
    }

    public static float getAimYaw() {
        return aimYaw;
    }

    public static float getAimPitch() {
        return aimPitch;
    }

    public static float getServerYaw() {
        if (aiming) return Rotation.moveFix ? aimYaw : (Rotation.lastLookKnown ? Rotation.lastYaw : fallbackYaw());
        return Rotation.lastLookKnown ? Rotation.lastYaw : fallbackYaw();
    }

    public static float getServerPitch() {
        if (aiming) return Rotation.moveFix ? aimPitch : (Rotation.lastLookKnown ? Rotation.lastPitch : fallbackPitch());
        return Rotation.lastLookKnown ? Rotation.lastPitch : fallbackPitch();
    }

    public static float getSentYaw() {
        return aiming ? aimYaw : getServerYaw();
    }

    public static float getSentPitch() {
        return aiming ? aimPitch : getServerPitch();
    }

    public static boolean isAlignedFor(double eps) {
        if (!aiming) return true;
        return Math.abs(MathHelper.wrapDegrees(aimYaw - getServerYaw())) <= eps
            && Math.abs(aimPitch - getServerPitch()) <= eps;
    }

    private static float fallbackYaw() {
        return meteordevelopment.meteorclient.MeteorClient.mc.player != null ? meteordevelopment.meteorclient.MeteorClient.mc.player.getYaw() : 0.0F;
    }

    private static float fallbackPitch() {
        return meteordevelopment.meteorclient.MeteorClient.mc.player != null ? meteordevelopment.meteorclient.MeteorClient.mc.player.getPitch() : 0.0F;
    }
}
