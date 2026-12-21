package com.griefkit.modules.trident;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.MathHelper;

/**
 * Minimal silent-rotation state for {@link Trident}.
 *
 * <p>This is a trimmed port of OpenBep's {@code RotationUtils}; only the "full
 * instant" mode the trident module uses is kept. The rotation is written to the
 * player's movement packets by {@code TridentClientPlayerEntityMixin} and to the
 * elytra physics by {@code TridentEntityMixin}, so the camera never moves while
 * the server and the client both fly where the module aims.</p>
 */
public final class TridentRotation {
    private static TridentRotation INSTANCE;

    private float serverYaw;
    private float serverPitch;
    private Float finalYaw;
    private Float finalPitch;
    private float currentYaw;
    private float currentPitch;
    private Object owner;
    private int ownerPriority;
    private boolean initialized;

    private TridentRotation() {
        MeteorClient.EVENT_BUS.subscribe(this);
    }

    public static TridentRotation get() {
        if (INSTANCE == null) INSTANCE = new TridentRotation();
        return INSTANCE;
    }

    @EventHandler(priority = -200)
    private void onPacketSent(PacketEvent.Sent event) {
        if (MeteorClient.mc.player == null) return;
        if (event.packet instanceof PlayerMoveC2SPacket packet && packet.changesLook()) {
            serverYaw = packet.getYaw(serverYaw);
            serverPitch = packet.getPitch(serverPitch);
            if (!initialized) {
                initialized = true;
                currentYaw = serverYaw;
                currentPitch = serverPitch;
            }
        }
    }

    @EventHandler
    private void onGameLeft(GameLeftEvent event) {
        clearAll();
        initialized = false;
        serverYaw = 0.0F;
        serverPitch = 0.0F;
        currentYaw = 0.0F;
        currentPitch = 0.0F;
    }

    public boolean setRotationFullInstant(Object owner, int priority, float yaw, float pitch) {
        if (MeteorClient.mc.player == null) return false;
        if (this.owner != null && this.owner != owner && priority <= this.ownerPriority) return false;

        if (!initialized) {
            serverYaw = MeteorClient.mc.player.getYaw();
            serverPitch = MeteorClient.mc.player.getPitch();
            initialized = true;
        }

        yaw = shortestYaw(yaw);
        this.owner = owner;
        this.ownerPriority = owner == null ? 0 : priority;
        finalYaw = yaw;
        finalPitch = MathHelper.clamp(pitch, -90.0F, 90.0F);
        currentYaw = yaw;
        currentPitch = finalPitch;
        return true;
    }

    public void clearRotations(Object owner) {
        if (this.owner == null || this.owner == owner) clearAll();
    }

    private void clearAll() {
        finalYaw = null;
        finalPitch = null;
        owner = null;
        ownerPriority = 0;
    }

    public boolean isRotating() {
        return finalYaw != null || finalPitch != null;
    }

    public boolean isOwner(Object owner) {
        return this.owner == owner;
    }

    public float getRotationYaw() {
        if (!isRotating() || MeteorClient.mc.player == null) {
            return MeteorClient.mc.player == null ? 0.0F : MeteorClient.mc.player.getYaw();
        }
        return currentYaw;
    }

    public float getRotationPitch() {
        if (!isRotating() || MeteorClient.mc.player == null) {
            return MeteorClient.mc.player == null ? 0.0F : MeteorClient.mc.player.getPitch();
        }
        return currentPitch;
    }

    public float getSentYaw() {
        return isRotating() ? shortestYaw(getRotationYaw()) : (MeteorClient.mc.player == null ? 0.0F : MeteorClient.mc.player.getYaw());
    }

    public float getSentPitch() {
        return isRotating() ? getRotationPitch() : (MeteorClient.mc.player == null ? 0.0F : MeteorClient.mc.player.getPitch());
    }

    public Float getMovementYaw() {
        return isRotating() ? currentYaw : null;
    }

    public Float getMovementPitch() {
        return isRotating() ? currentPitch : null;
    }

    public float getServerYaw() {
        return serverYaw;
    }

    public float getServerPitch() {
        return serverPitch;
    }

    private float shortestYaw(float yaw) {
        return serverYaw + MathHelper.wrapDegrees(yaw - serverYaw);
    }
}
