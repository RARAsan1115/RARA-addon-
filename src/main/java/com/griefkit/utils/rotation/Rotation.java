package com.griefkit.utils.rotation;

import com.griefkit.events.KeyboardInputEvent;
import com.griefkit.mixin.PlayerInteractItemC2SPacketAccessor;
import com.griefkit.utils.entity.MoveFixUtil;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * Ported from LeavesHack's rotation system.
 *
 * <p>With move-fix disabled, rotations are sent as immediate full/look packets
 * and snapped back after the action. With move-fix enabled, the camera stays
 * untouched, outgoing movement packets are rewritten, and keyboard input plus
 * the client-side velocity step use the server-facing yaw.</p>
 */
public class Rotation {
    public static final Rotation INSTANCE = new Rotation();

    private Rotation() {
        MeteorClient.EVENT_BUS.subscribe(this);
    }

    // Defaults match LeavesHack's GlobalSetting rotation group.
    public static boolean moveFix = false;
    public static boolean grimRotation = true;
    public static boolean snapBackEnabled = true;

    public static float rotationYaw = 0;
    public static float rotationPitch = 0;
    public static boolean rotation = false;
    public static float targetYaw = 0;
    public static float targetPitch = 0;
    public static float lastYaw = 0;
    public static float lastPitch = 0;
    public static boolean lastGround;
    public static boolean lastLookKnown = false;

    public static void snapAt(float yaw, float pitch) {
        if (moveFix) {
            rotation = true;
            targetPitch = pitch;
            targetYaw = yaw;
            return;
        }
        sendSnapPacket(yaw, pitch);
    }

    public static void elytraSnapAt(float yaw, float pitch) {
        rotation = true;
        targetPitch = pitch;
        targetYaw = yaw;
    }

    public static void snapBack() {
        if (!snapBackEnabled) return;
        if (moveFix) return;
        if (mc.player == null) return;
        // Leaves sends a full position+look packet when snapping back, regardless of grimRotation.
        //? if >=1.21.5 {
        sendPacket(new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), rotationYaw, rotationPitch, mc.player.isOnGround(), mc.player.horizontalCollision));
        //?} else {
        /*sendPacket(new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), rotationYaw, rotationPitch, mc.player.isOnGround()));
        *///?}
    }

    private static void sendSnapPacket(float yaw, float pitch) {
        if (mc.player == null) return;
        if (grimRotation) {
            //? if >=1.21.5 {
            sendPacket(new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), yaw, pitch, mc.player.isOnGround(), mc.player.horizontalCollision));
            //?} else {
            /*sendPacket(new PlayerMoveC2SPacket.Full(mc.player.getX(), mc.player.getY(), mc.player.getZ(), yaw, pitch, mc.player.isOnGround()));
            *///?}
        } else {
            //? if >=1.21.5 {
            sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, mc.player.isOnGround(), mc.player.horizontalCollision));
            //?} else {
            /*sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, mc.player.isOnGround()));
            *///?}
        }
    }

    public static void clear() {
        rotation = false;
    }

    public static void release(int ticks) {
        rotation = false;
    }

    public static void setServerYaw(float yaw) {
        targetYaw = yaw;
        rotation = true;
    }

    public static void setServerPitch(float pitch) {
        targetPitch = pitch;
        rotation = true;
    }

    public static void setMoveMode(MoveMode mode, int i) {
        // Kept for source compatibility with the older simplified rotation helper.
    }

    public enum MoveMode {
        Forward,
        None
    }

    public static void sendPacket(Packet<?> packet) {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(packet);
        }
    }

    public static void snapAt(Vec3d directionVec) {
        float[] angle = getRotation(directionVec);
        snapAt(angle[0], angle[1]);
    }

    public static void snapAt(Box box) {
        snapAt(getClosestPointToEye(mc.player.getEyePos(), box));
    }

    @EventHandler
    public void onKeyInput(KeyboardInputEvent event) {
        if (!Rotation.rotation) return;
        MoveFixUtil.fixMovement(event, Rotation.targetYaw);
    }

    @EventHandler(priority = -999)
    public void onPacketSend(PacketEvent.Send event) {
        if (mc.player == null || event.isCancelled()) return;
        if (event.packet instanceof PlayerInteractItemC2SPacket packet && rotation) {
            ((PlayerInteractItemC2SPacketAccessor) packet).griefkit$setYaw(targetYaw);
            ((PlayerInteractItemC2SPacketAccessor) packet).griefkit$setPitch(targetPitch);
        }
        if (event.packet instanceof PlayerMoveC2SPacket packet) {
            if (packet.changesLook()) {
                lastYaw = packet.getYaw(lastYaw);
                lastPitch = packet.getPitch(lastPitch);
                lastLookKnown = true;
            }
            lastGround = packet.isOnGround();
        }
    }

    public static Vec3d getClosestPointToEye(Vec3d eyePos, Box box) {
        double x = eyePos.x;
        double y = eyePos.y;
        double z = eyePos.z;

        if (eyePos.x < box.minX) x = box.minX;
        else if (eyePos.x > box.maxX) x = box.maxX;

        if (eyePos.y < box.minY) y = box.minY;
        else if (eyePos.y > box.maxY) y = box.maxY;

        if (eyePos.z < box.minZ) z = box.minZ;
        else if (eyePos.z > box.maxZ) z = box.maxZ;

        return new Vec3d(x, y, z);
    }

    public static float[] getRotation(Vec3d eyesPos, Vec3d vec) {
        double diffX = vec.x - eyesPos.x;
        double diffY = vec.y - eyesPos.y;
        double diffZ = vec.z - eyesPos.z;
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f;
        float pitch = (float) (-Math.toDegrees(Math.atan2(diffY, diffXZ)));
        return new float[]{MathHelper.wrapDegrees(yaw), MathHelper.wrapDegrees(pitch)};
    }

    public static float[] getRotation(Vec3d vec) {
        Vec3d eyesPos = mc.player.getEyePos();
        return getRotation(eyesPos, vec);
    }

    /** Look vector from pitch/yaw, matching vanilla/OpenBep RotationUtils. */
    public static Vec3d getRotationVector(float pitch, float yaw) {
        float pitchRad = pitch * (float) (Math.PI / 180.0);
        float yawRad = -yaw * (float) (Math.PI / 180.0);
        float cosPitch = MathHelper.cos(pitchRad);
        float sinPitch = MathHelper.sin(pitchRad);
        float cosYaw = MathHelper.cos(yawRad);
        float sinYaw = MathHelper.sin(yawRad);
        return new Vec3d(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
    }

    /** Yaw/pitch pair looking from src to dest, matching OpenBep RotationUtils. */
    public static float[] getRotationsTo(Vec3d src, Vec3d dest) {
        double diffX = dest.x - src.x;
        double diffY = dest.y - src.y;
        double diffZ = dest.z - src.z;
        double yaw = Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0;
        double pitch = -Math.toDegrees(Math.atan2(diffY, Math.hypot(diffX, diffZ)));
        return new float[]{MathHelper.wrapDegrees((float) yaw), MathHelper.wrapDegrees((float) pitch)};
    }
}
