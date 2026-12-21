package com.griefkit.modules.trident;

import com.griefkit.utils.CompatUtils;
import meteordevelopment.meteorclient.events.entity.player.PlayerMoveEvent;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.mixininterface.IVec3d;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientTickEndC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.RaycastContext;

/**
 * Rocketless elytra flight with a Riptide trident, in open air, at any height and
 * in any weather, using a fake block and fake water only the anticheat sees.
 *
 * <p>Full 1:1 port of OpenBep's {@code TridentFly} (Yarn / Meteor, 1.21.11). The
 * Baritone integration was removed on request. The chest-swap feature is a
 * self-contained port of {@code ChestSwapGlide}.</p>
 *
 * <p>Needs a Riptide trident, a water bucket, a spyglass/shield/goat horn (for
 * the start-use trick) and any full block in the hotbar.</p>
 */
public class Trident extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgSteering = settings.createGroup("Steering");

    private final Setting<Boolean> useTrick = sgGeneral.add(new BoolSetting.Builder()
        .name("start-use-trick")
        .description("Newer Grim only counts a riptide if the hand was using an item first. A spyglass, shield or goat horn is started, then the trident swapped in before the release.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> autoTakeoff = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-takeoff")
        .description("When on and not gliding, hop off the ground and deploy the glide (retried each tick once airborne). Needs an elytra equipped.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> maxSpeed = sgGeneral.add(new IntSetting.Builder()
        .name("max-speed")
        .description("Cruising speed cap in blocks per second. 80 is a safe highway default; 720 = no cap.")
        .defaultValue(80)
        .range(1, 720)
        .sliderRange(1, 200)
        .build()
    );

    private final Setting<Boolean> chestSwap = sgGeneral.add(new BoolSetting.Builder()
        .name("chest-swap")
        .description("Swap the elytra for a chestplate between glide bursts so it never loses durability, while the glide is kept alive for Grim. Carry a chestplate in the hotbar.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> chestSwapInterval = sgGeneral.add(new IntSetting.Builder()
        .name("chest-swap-interval")
        .description("Ticks between chest-swap glide restarts. Longer means fewer packets but a longer floating counter (kick at 80 ticks).")
        .defaultValue(8)
        .range(4, 20)
        .sliderRange(4, 16)
        .visible(chestSwap::get)
        .build()
    );

    private final Setting<Boolean> debugLog = sgGeneral.add(new BoolSetting.Builder()
        .name("debug-log")
        .description("Print a trace of every decision to chat.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> autoForward = sgSteering.add(new BoolSetting.Builder()
        .name("auto-forward")
        .description("Fly forward by itself, as if W were held (A/D/S still steer, no hover).")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> hover = sgSteering.add(new BoolSetting.Builder()
        .name("hover")
        .description("No WASD: stop and stay in the air. WASD flies that way from where you look; space and sneak move the held height. Sneak alone drops straight down.")
        .defaultValue(true)
        .build()
    );

    private final Setting<PushSteering> pushSteering = sgSteering.add(new EnumSetting.Builder<PushSteering>()
        .name("push-steering")
        .description("Smart: look and pushes are worked out every tick to bring your flight closest to where you steer. Elytra: pushes only add speed along the way you fly. Aimed: pushes snap you onto where you steer.")
        .defaultValue(PushSteering.Smart)
        .build()
    );

    private final Setting<Integer> turnAngle = sgSteering.add(new IntSetting.Builder()
        .name("turn-push-angle")
        .description("Aimed: a push goes out at once when where you steer is more than this many degrees off where you fly. 180 = never.")
        .defaultValue(60)
        .range(15, 180)
        .sliderRange(15, 180)
        .visible(() -> pushSteering.get() == PushSteering.Aimed)
        .build()
    );

    private final Setting<Boolean> constantPush = sgSteering.add(new BoolSetting.Builder()
        .name("constant-push")
        .description("Aimed: keeps you on course with a push as often as the anticheat allows whenever you fly more than 8 degrees off where you steer.")
        .defaultValue(true)
        .visible(() -> pushSteering.get() == PushSteering.Aimed)
        .build()
    );

    private static final int MIN_PUSH_TICKS = 3;
    private static final long MIN_PUSH_MS = 465L;
    private static final float STEADY_ANGLE = 8.0F;
    private static final int FILLERS = 11;
    private static final double DIP_VY = -0.06;
    private static final double DIP_COUNTS = -0.0325;
    private static final double DUE_TICKS = 40.0;
    private static final int NO_LIMIT = 720;
    private static final float[] PUSH_PITCHES = new float[]{0.0F, -1.0F, -2.0F, -3.0F, -5.0F, -10.0F, -15.0F, -20.0F, -30.0F};
    private static final float SMALL_TILT = -3.0F;

    private double target;
    private int ticks;
    private int lastPushTick;
    private long lastPushMs;
    private boolean pushNext;
    private boolean burstAfterTick;
    private boolean restoreAfterTick;
    private float sentYaw = Float.NaN;
    private float sentPitch = Float.NaN;
    private boolean tickEndHeld;
    private boolean tickEndReleasing;
    private int serverSlot;
    private float realYaw;
    private float realPitch;
    private float lockedYaw;
    private float lockedPitch;
    private float plannedPushPitch;
    private float plannedDirYaw;
    private boolean plannedAim;
    private boolean plannedTurn;
    private boolean plannedSmart;
    private boolean plannedUp;
    private int climbing;
    private boolean spoofed;
    private volatile boolean setbackSeen;
    private int lastSetbackTick = -100;
    private Items_ items;
    private int planCarpetY;
    private boolean planDirect;
    private long windowStart;
    private boolean hovering;
    private Vec3d savedVelocity;
    private boolean hoverSetback;
    private int hoverDropTick = -100;
    private int airborneTicks;
    private boolean warnedNoElytra;
    private boolean plannedVertical;
    private boolean sentFloating = true;
    private boolean dipStarted;
    private long lastMoveSentMs;
    private long lastSureMs;
    private double lastSentY = Double.NaN;
    private int sentDipRun;
    private long groundNearSinceMs = -1L;
    private boolean teleportAnswer;
    private boolean answerSending;
    private final double[] gv = new double[3];
    private final double[] gv2 = new double[3];
    private double tvx;
    private double tvy;
    private double tvz;
    private double pvx;
    private double pvy;
    private double pvz;
    private float bestYaw;
    private float bestPitch;
    private double pushStrength = 3.0;
    private double lastAimSpeed;
    private String lastWhy;
    private int lastWhyTick;
    private int tTicks;
    private int tPushDue;
    private int tPushLanded;
    private int tSetback;
    private int tBurstSent;
    private boolean horizKeys;
    private int setbackStreak;
    private int chunkPaceWarnTick = -100;
    private int recoverUntilTick = -100;
    private final TridentChestSwap glideSwap = new TridentChestSwap();

    private static int ghostSeq = 1000000;

    public Trident() {
        super(Categories.Movement, "trident", "Rocketless elytra flight with a Riptide trident, open air, any height, any weather. Needs a Riptide trident, a water bucket, a spyglass/shield and any full block.");
    }

    private static synchronized int nextGhostSequence() {
        return ghostSeq++;
    }

    private TridentRotation rot() {
        return TridentRotation.get();
    }

    private void dbg(String msg) {
        if (debugLog.get()) info("%s", msg);
    }

    private boolean supportedGlide() {
        return mc.player != null
            && mc.player.isAlive()
            && mc.player.isGliding()
            && !mc.player.isOnGround()
            && !mc.player.hasVehicle()
            && !mc.player.isTouchingWater()
            && !mc.player.isInLava();
    }

    private String flightContext() {
        return mc.player == null
            ? "no player"
            : String.format(
                "trident at %.0f b/s, Y %.0f, pitch %.0f",
                mc.player.getVelocity().horizontalLength() * 20.0,
                mc.player.getY(),
                mc.player.getPitch()
            );
    }

    private void emitTelemetry() {
        if (!debugLog.get()) {
            tTicks = tPushDue = tPushLanded = tSetback = tBurstSent = 0;
        } else if (mc.player != null && ++tTicks >= 20) {
            double spd = mc.player.getVelocity().horizontalLength() * 20.0;
            double drift = mc.player.getY() - target;
            String swap = !chestSwap.get() ? "no-swap" : (glideSwap.isEngaged() ? "swap+" + glideSwap.bursts() : "swap-off");
            ItemStack ely = mc.player.getEquippedStack(EquipmentSlot.CHEST);
            String dur = !ely.isEmpty() && ely.getMaxDamage() != 0 ? "ely " + (ely.getMaxDamage() - ely.getDamage()) : "ely?";
            info(
                "trident 1s: push %d/%d due, %d burst | setback %d | %.0f b/s | dY %+.2f | %s | %s",
                tPushLanded, tPushDue, tBurstSent, tSetback, spd, drift, swap, dur
            );
            tTicks = tPushDue = tPushLanded = tSetback = tBurstSent = 0;
        }
    }

    @Override
    public String getInfoString() {
        if (mc.player == null) return null;
        if (!mc.player.isGliding()) return autoTakeoff.get() ? "taking off" : "not gliding";

        String base;
        if (hovering) {
            base = "hover";
        } else {
            base = String.format("%.0f b/s", mc.player.getVelocity().horizontalLength() * 20.0);
        }

        if (chestSwap.get() && glideSwap.isEngaged()) base = base + " | no-wear";
        return base;
    }

    private boolean why(String reason) {
        if (!reason.equals(lastWhy) || ticks - lastWhyTick >= 40) {
            if (!reason.equals(lastWhy)) warning("No push: %s.", reason);
            dbg("trident: no push, " + reason);
            lastWhy = reason;
            lastWhyTick = ticks;
        }
        return false;
    }

    private int selectedSlot() {
        return CompatUtils.getSelectedSlot(mc.player.getInventory());
    }

    private void holdSlot(int slot) {
        if (mc.getNetworkHandler() != null && slot >= 0 && slot != serverSlot) {
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
            serverSlot = slot;
        }
    }

    @Override
    public void onActivate() {
        ticks = 0;
        lastPushTick = -100;
        lastPushMs = 0L;
        pushNext = burstAfterTick = restoreAfterTick = false;
        spoofed = false;
        target = mc.player == null ? 0.0 : Math.round(mc.player.getY()) + 0.03;
        setbackSeen = false;
        lastSetbackTick = -100;
        hovering = false;
        hoverSetback = false;
        hoverDropTick = -100;
        airborneTicks = 0;
        setbackStreak = 0;
        recoverUntilTick = -100;
        plannedVertical = false;
        warnedNoElytra = false;
        lastWhy = null;
        lastWhyTick = -100;
        if (mc.player != null) serverSlot = selectedSlot();
        resetFloatTracker();
    }

    @Override
    public void onDeactivate() {
        if (mc.player != null) {
            restoreRotation();
            if (restoreAfterTick || pushNext) holdSlot(selectedSlot());
        }

        pushNext = burstAfterTick = restoreAfterTick = false;
        plannedVertical = false;
        releaseTickEnd();
        if (hovering && savedVelocity != null && mc.player != null) {
            mc.player.setVelocity(savedVelocity);
        }

        hovering = false;
        TridentChestSwap.releasePongs(this);
        glideSwap.reset();
    }

    @EventHandler(priority = 200)
    private void onGameLeft(GameLeftEvent event) {
        onDeactivate();
    }

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null) return;

        ticks++;
        emitTelemetry();
        if (!sentFloating && System.currentTimeMillis() - lastMoveSentMs >= 100L) {
            markSure(lastMoveSentMs);
            dipStarted = false;
        }

        if (setbackSeen) {
            setbackSeen = false;
            tSetback++;
            setbackStreak = ticks - lastSetbackTick <= 60 ? setbackStreak + 1 : 1;
            lastSetbackTick = ticks;
            sentFloating = true;
            dipStarted = false;
            sentDipRun = 0;
            if (hovering) {
                savedVelocity = mc.player.getVelocity();
                hoverSetback = true;
            }

            if (pushNext) {
                pushNext = false;
                restoreAfterTick = true;
                dbg("trident: push dropped, set back before it");
            }

            if (setbackStreak >= 3 && recoverUntilTick < ticks) {
                recoverUntilTick = ticks + 40;
                dbg("trident: setback spiral - standing down ~2 s to let Grim resync");
            }
        }

        if (!pushNext && !burstAfterTick && !restoreAfterTick) serverSlot = selectedSlot();

        if (ticks < recoverUntilTick) {
            pushNext = burstAfterTick = false;
            restoreRotation();
            holdSlot(selectedSlot());
            TridentChestSwap.releasePongs(this);
            glideSwap.tick(false, chestSwapInterval.get());
        } else if (!mc.player.isGliding()) {
            if (pushNext) restoreAfterTick = true;

            pushNext = false;
            hovering = false;
            target = Math.round(mc.player.getY()) + 0.03;
            glideSwap.tick(false, chestSwapInterval.get());
            if (autoTakeoff.get()) attemptTakeoff();
        } else {
            double y = mc.player.getY();
            double vy = mc.player.getVelocity().y;
            double speed = mc.player.getVelocity().horizontalLength() * 20.0;
            boolean up = mc.options.jumpKey.isPressed();
            boolean down = mc.options.sneakKey.isPressed();
            int climb = up != down ? (up ? 1 : -1) : 0;
            if (climb != 0) {
                target = y;
            } else if (climbing != 0) {
                target = vy > 0.0
                    ? Math.ceil(y + vy * vy / 0.12 - 0.03) + 0.03
                    : (vy < -0.1 ? Math.floor(y + 1.5 * vy + 0.03) + 0.03 : Math.floor(y + 0.5) + 0.03);
            }

            climbing = climb;
            realYaw = mc.player.getYaw();
            realPitch = mc.player.getPitch();
            int sideKeys = (mc.options.rightKey.isPressed() ? 1 : 0) - (mc.options.leftKey.isPressed() ? 1 : 0);
            int fwdKeys = (!mc.options.forwardKey.isPressed() && !autoForward.get() ? 0 : 1)
                - (mc.options.backKey.isPressed() ? 1 : 0);
            boolean steerKeys = hover.get();
            boolean keys = sideKeys != 0 || fwdKeys != 0;
            horizKeys = keys;
            float moveOffset = steerKeys ? (float) Math.toDegrees(Math.atan2(sideKeys, fwdKeys)) : 0.0F;
            boolean wasHovering = hovering;
            hovering = steerKeys && !keys && climb == 0;
            if (hovering && wasHovering && !pushNext && !burstAfterTick && antiFloatDue()) {
                hovering = false;
                hoverDropTick = ticks;
                dbg(String.format("trident: anti-float drop tick (%.1f b/s kept)", speed));
            }

            boolean verticalOnly = climb != 0 && !keys;
            if (hovering) {
                if (!wasHovering) {
                    savedVelocity = mc.player.getVelocity();
                    hoverSetback = false;
                    dbg(String.format("trident: hover at y %.2f, %.1f b/s kept", y, speed));
                }

                if (pushNext) {
                    pushNext = false;
                    restoreAfterTick = true;
                }
            } else if (smartSteering()) {
                smartTick(y, speed, realYaw + moveOffset);
            } else {
                classicTick(y, vy, speed, moveOffset);
            }

            glideSwap.tick(
                chestSwap.get()
                    && supportedGlide()
                    && !hovering
                    && !verticalOnly
                    && ticks - lastSetbackTick > 3
                    && !burstAfterTick
                    && !pushNext
                    && !restoreAfterTick,
                chestSwapInterval.get()
            );
        }
    }

    private void attemptTakeoff() {
        if (!mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            if (!warnedNoElytra) {
                warning("Auto-takeoff needs an elytra equipped.");
                warnedNoElytra = true;
            }
        } else {
            warnedNoElytra = false;
            if (mc.player.isOnGround()) {
                airborneTicks = 0;
                mc.player.jump();
            } else if (!mc.player.isTouchingWater() && !mc.player.hasVehicle()) {
                if (++airborneTicks >= 2) {
                    if (mc.player.checkGliding()) {
                        mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(
                            mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
                        target = mc.player.getY() + 30.0;
                    }
                }
            }
        }
    }

    @EventHandler
    private void onMove(PlayerMoveEvent event) {
        if (event.type == MovementType.SELF) {
            if (hovering) {
                ((IVec3d) event.movement).meteor$set(0.0, 0.0, 0.0);
            }
        }
    }

    @EventHandler(priority = 200)
    private void onSend(PacketEvent.Send event) {
        if (mc.player == null) return;

        if (event.packet instanceof TeleportConfirmC2SPacket) {
            teleportAnswer = true;
            return;
        }

        if (teleportAnswer && event.packet instanceof PlayerMoveC2SPacket packet && packet.changesPosition()) {
            teleportAnswer = false;
            answerSending = true;
            return;
        }

        if (event.packet instanceof PlayerInteractItemC2SPacket || event.packet instanceof PlayerInteractBlockC2SPacket) {
            long now = System.currentTimeMillis();
            if (now - windowStart >= 300L) {
                windowStart = now;
            }
            return;
        }

        if (!(event.packet instanceof PlayerMoveC2SPacket packet) || !packet.changesLook()) return;

        // Rewrite the outgoing look to the silent rotation. The vanilla subclasses
        // are kept so the position/look/ground flags stay exactly as sent.
        float yaw = rot().getSentYaw();
        float pitch = rot().getSentPitch();
        boolean changePosition = packet.changesPosition();
        boolean changeLook = packet.changesLook();
        boolean onGround = packet.isOnGround();
        boolean collision = packet.horizontalCollision();
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        if (changePosition && !hovering) {
            x = packet.getX(x);
            y = packet.getY(y);
            z = packet.getZ(z);
        }

        if (changePosition && changeLook) {
            event.packet = new PlayerMoveC2SPacket.Full(x, y, z, yaw, pitch, onGround, collision);
        } else if (changePosition) {
            event.packet = new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, onGround, collision);
        } else if (changeLook) {
            event.packet = new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, onGround, collision);
        } else {
            event.packet = new PlayerMoveC2SPacket.OnGroundOnly(onGround, collision);
        }
    }

    @EventHandler(priority = 300)
    private void onSendTickEnd(PacketEvent.Send event) {
        if (event.packet instanceof ClientTickEndC2SPacket && !tickEndReleasing && mc.player != null && burstAfterTick) {
            event.cancel();
            tickEndHeld = true;
        }
    }

    private void releaseTickEnd() {
        if (tickEndHeld) {
            tickEndHeld = false;
            if (mc.getNetworkHandler() != null) {
                tickEndReleasing = true;
                try {
                    mc.getNetworkHandler().sendPacket(ClientTickEndC2SPacket.INSTANCE);
                } finally {
                    tickEndReleasing = false;
                }
            }
        }
    }

    private float burstYaw() {
        return !Float.isNaN(sentYaw) ? sentYaw : lockedYaw;
    }

    private float burstPitch() {
        return !Float.isNaN(sentPitch) ? sentPitch : lockedPitch;
    }

    @EventHandler
    private void onSent(PacketEvent.Sent event) {
        if (mc.player == null || mc.world == null) return;

        if (event.packet instanceof PlayerMoveC2SPacket packet) {
            if (packet.changesLook()) {
                sentYaw = packet.getYaw(0.0F);
                sentPitch = packet.getPitch(0.0F);
            }

            if (answerSending) {
                answerSending = false;
                if (packet.changesPosition()) {
                    lastSentY = packet.getY(lastSentY);
                }
            } else {
                trackSentMove(packet);
            }
        }
    }

    @EventHandler
    private void onReceive(PacketEvent.Receive event) {
        if (event.packet instanceof PlayerPositionLookS2CPacket) {
            setbackSeen = true;
        }
    }

    @EventHandler
    private void onPostTick(TickEvent.Post event) {
        try {
            postTick();
        } finally {
            releaseTickEnd();
        }
    }

    private void postTick() {
        if (mc.player == null) return;

        if (hovering && savedVelocity != null) {
            mc.player.setVelocity(savedVelocity);
        }

        if (restoreAfterTick) {
            restoreAfterTick = false;
            holdSlot(selectedSlot());
            TridentChestSwap.releasePongs(this);
        }

        if (burstAfterTick) {
            burstAfterTick = false;
            if (setbackSeen) {
                dbg("trident: no burst, set back this tick");
                restoreRotation();
                return;
            }

            lockedPitch = plannedPushPitch;
            if (plannedVertical) {
                plannedVertical = false;
                lockedYaw = plannedDirYaw;
            } else if (plannedSmart) {
                plannedSmart = false;
                tvx = pvx;
                tvy = pvy;
                tvz = pvz;
                Vec3d v = mc.player.getVelocity();
                pushStrength = riptideBoost() / 20.0;
                bestPush(v.x, v.y, v.z, plannedUp);
                lockedYaw = plannedDirYaw + MathHelper.wrapDegrees(bestYaw - plannedDirYaw);
                lockedPitch = bestPitch;
            } else {
                lockedYaw = plannedAim
                    ? aimPush(mc.player.getVelocity(), plannedDirYaw, lockedPitch, plannedTurn)
                    : flightYaw(mc.player.getVelocity(), plannedDirYaw);
            }

            double after = glideStep(
                mc.player.getVelocity().add(pushVector(lockedYaw, lockedPitch, riptideBoost() / 20.0)),
                lockedYaw,
                lockedPitch
            ).horizontalLength();

            if (!underCap(after)) {
                dbg(String.format("trident: push dropped, %.1f b/s past max-speed %d", after * 20.0, maxSpeed.get()));
            } else if (planColumn(mc.player.getY()) && levelLookClear() && paperWindowOk(0L)) {
                sendBurst();
                pushNext = true;
            }
        }

        restoreRotation();
    }

    private boolean smartSteering() {
        return pushSteering.get() == PushSteering.Smart;
    }

    private void smartTick(double y, double speed, float steerYaw) {
        Vec3d m = mc.player.getVelocity();
        pushStrength = riptideBoost() / 20.0;
        double s = m.horizontalLength() + (horizKeys ? pushStrength : 0.0);
        double rad = Math.toRadians(steerYaw);
        tvx = -Math.sin(rad) * s;
        tvz = Math.cos(rad) * s;
        tvy = vyStar(y, speed);

        if (pushNext) {
            pushNext = false;
            push(lockedYaw, lockedPitch);
            restoreAfterTick = true;
            smartLook(lockedYaw, lockedPitch, true);
        } else {
            float yaw = realYaw + MathHelper.wrapDegrees(glideYaw(m.x, m.z) - realYaw);
            float pitch = pitchFor(m.x, m.y, m.z, yaw, tvy);

            if (pushReady(speed, 50L)) {
                tPushDue++;
                boolean up = pushPathClear(m, yaw, -15.0F);
                glide(m.x, m.y, m.z, yaw, 90.0F, gv2);
                double ldx = gv2[0];
                double ldy = gv2[1];
                double ldz = gv2[2];
                double pushCost = bestPush(ldx, ldy, ldz, up);

                if (pushCost < Double.MAX_VALUE) {
                    glide(
                        ldx + pushX(bestYaw, bestPitch),
                        ldy + pushY(bestPitch),
                        ldz + pushZ(bestYaw, bestPitch),
                        bestYaw,
                        bestPitch,
                        gv
                    );
                    if (!underCap(Math.hypot(gv[0], gv[2]))) pushCost = Double.MAX_VALUE;
                }

                glide(m.x, m.y, m.z, yaw, pitch, gv);
                double g1x = gv[0];
                double g1y = gv[1];
                double g1z = gv[2];
                float yaw2 = glideYaw(g1x, g1z);
                glide(g1x, g1y, g1z, yaw2, pitchFor(g1x, g1y, g1z, yaw2, tvy), gv);
                double waitCost = cost(gv[0], gv[1], gv[2], true);

                if (pushCost < waitCost) {
                    if (planColumn(y + ldy) && paperWindowOk(60L)) {
                        pitch = 90.0F;
                        plannedSmart = true;
                        plannedUp = up;
                        plannedDirYaw = yaw;
                        plannedPushPitch = 0.0F;
                        pvx = tvx;
                        pvy = climbing == 0 ? vyStar(y + ldy, speed) : tvy;
                        pvz = tvz;
                        burstAfterTick = true;
                    } else {
                        float seek = bandSeekPitch(m, y, yaw);
                        if (!Float.isNaN(seek)) pitch = seek;
                    }
                }
            }

            if (!burstAfterTick
                && climbing == 0
                && Math.abs(target - y) < 0.1
                && inWaterBand(y)
                && pushReady(speed, 100L)
                && m.horizontalLength() * 0.98 + pushStrength <= speedCap() + 1.0E-6) {
                pitch = pitchFor(m.x, m.y, m.z, yaw, (target - y + 0.0784) / 1.98);
            }

            if (!burstAfterTick && antiFloatDue()) {
                pitch = pitchFor(m.x, m.y, m.z, yaw, -0.06);
                dbg(String.format("trident: anti-float dip at y %.2f", y));
            }

            smartLook(yaw, pitch, false);
        }
    }

    private void classicTick(double y, double vy, double speed, float moveOffset) {
        double err = target - y;
        double wantVy = climbing > 0
            ? 0.6
            : (climbing < 0
                ? -0.8
                : (Math.abs(err) < 2.0 ? MathHelper.clamp(err * 0.35, -0.3, 0.2) : MathHelper.clamp(err * 0.12, -0.6, 0.5)));
        float pitchLimit = climbing != 0 ? 50.0F : 35.0F;
        double hs = Math.max(speed / 20.0, 0.5);
        float level = (float) (-Math.toDegrees(Math.asin(Math.min(1.0, 0.02 / (0.128 * hs)))));
        double gain = MathHelper.clamp(224.0 / hs, 20.0, 160.0);
        float pitch = (float) Math.max(-pitchLimit, Math.min(pitchLimit - 5.0F, (vy - wantVy) * gain + level));
        if (speed < 15.0) pitch = Math.max(pitch, -3.0F);

        float yaw = realYaw + moveOffset;
        boolean elytraSteer = pushSteering.get() == PushSteering.Elytra;
        boolean aimed = !elytraSteer;
        boolean turnPush = false;
        Vec3d motion = mc.player.getVelocity();

        if (aimed && speed > 10.0) {
            float vYaw = (float) Math.toDegrees(Math.atan2(-motion.x, motion.z));
            turnPush = turnAngle.get() < 180 && Math.abs(MathHelper.wrapDegrees(yaw - vYaw)) > turnAngle.get();
        }

        boolean constant = aimed && constantPush.get();
        boolean steadyPush = false;
        if (constant && speed > 10.0) {
            float vYaw = (float) Math.toDegrees(Math.atan2(-motion.x, motion.z));
            steadyPush = Math.abs(MathHelper.wrapDegrees(yaw - vYaw)) > STEADY_ANGLE;
        }

        float pushPitch = elytraSteer ? flightPitch(motion) : (turnPush ? 0.0F : (climbing > 0 ? climbPushPitch(vy) : 0.0F));
        if (climbing > 0 && !turnPush && !pushPathClear(motion, yaw, pushPitch)) pushPitch = 0.0F;

        float pushYaw = aimed ? aimPush(motion, yaw, pushPitch, turnPush || constant) : flightYaw(motion, yaw);

        if (pushNext) {
            pushNext = false;
            pitch = lockedPitch;
            yaw = lockedYaw;
            push(yaw, pitch);
            restoreAfterTick = true;
        } else if (pushReady(speed)
            && underCap(glideStep(motion.add(pushVector(pushYaw, pushPitch, riptideBoost() / 20.0)), pushYaw, pushPitch).horizontalLength())
            && planColumn(y + (vy - 0.08) * 0.98)
            && paperWindowOk(60L)) {
            pitch = 90.0F;
            plannedPushPitch = pushPitch;
            plannedAim = aimed;
            plannedTurn = turnPush || constant;
            plannedDirYaw = yaw;
            burstAfterTick = true;
            if (turnPush) {
                dbg(String.format("trident: turn push toward %.0f", realYaw + moveOffset));
            } else if (steadyPush) {
                dbg(String.format("trident: course push toward %.0f", realYaw + moveOffset));
            }
        }

        if (lastPushTick != ticks) yaw += jitter(yaw);

        if (lastPushTick != ticks && !burstAfterTick && antiFloatDue()) {
            pitch = pitchFor(motion.x, motion.y, motion.z, yaw, -0.06);
            dbg(String.format("trident: anti-float dip at y %.2f", y));
        }

        smartLook(yaw, pitch, false);
    }

    private void smartLook(float yaw, float pitch, boolean pushTick) {
        if (!pushTick) yaw += jitter(yaw);

        spoofed = true;
        rot().setRotationFullInstant(this, 0, yaw, pitch);
    }

    private void restoreRotation() {
        if (spoofed) {
            spoofed = false;
            rot().clearRotations(this);
        }
    }

    private float jitter(float yaw) {
        float d = Math.max(0.001F, Math.ulp(yaw) * 4.0F);
        return ticks % 2 == 0 ? d : -d;
    }

    private boolean planColumn(double y) {
        double over = y - Math.floor(y - 1.889);
        if (over < 1.895 && over < 2.09) {
            Items_ found = findItems();
            if (found == null) return false;

            int px = MathHelper.floor(mc.player.getX());
            int pz = MathHelper.floor(mc.player.getZ());
            int carpetY = MathHelper.floor(y - 1.889);
            if (carpetY + 1 > mc.world.getTopYInclusive()) {
                return why("above the build limit (y " + mc.world.getTopYInclusive() + ")");
            } else if (!mc.world.getBlockState(new BlockPos(px, carpetY + 1, pz)).isAir()) {
                return why("something where the water goes");
            } else {
                BlockPos carpetPos = new BlockPos(px, carpetY, pz);
                BlockState carpetCell = mc.world.getBlockState(carpetPos);
                if (!carpetCell.isAir()) {
                    if (!(carpetCell.getBlock() instanceof FluidBlock)
                        && carpetCell.isSideSolidFullSquare(mc.world, carpetPos, Direction.UP)) {
                        items = found;
                        planDirect = true;
                        planCarpetY = carpetY;
                        return true;
                    } else {
                        return why("a block under you the water can't go on");
                    }
                } else if (found.block < 0) {
                    return why("no full block in the hotbar (for the fake block under you)");
                } else {
                    items = found;
                    planDirect = false;
                    planCarpetY = carpetY;
                    return true;
                }
            }
        }
        return false;
    }

    private void sendBurst() {
        ClientPlayNetworkHandler con = mc.getNetworkHandler();
        if (con == null || items == null) return;

        int px = MathHelper.floor(mc.player.getX());
        int pz = MathHelper.floor(mc.player.getZ());
        serverSlot = selectedSlot();
        TridentChestSwap.holdPongsFor(this, 1000L);
        float useYaw = burstYaw();
        float usePitch = burstPitch();
        boolean dropped = false;

        if (!planDirect && items.block >= 0) {
            holdSlot(items.block);
            for (int i = 0; i < FILLERS; i++) {
                con.sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, nextGhostSequence(), useYaw, usePitch));
            }

            BlockPos cell = new BlockPos(px, planCarpetY, pz);
            con.sendPacket(new PlayerInteractBlockC2SPacket(
                Hand.MAIN_HAND,
                new BlockHitResult(new Vec3d(px + 0.5, planCarpetY + 1, pz + 0.5), Direction.UP, cell, false),
                nextGhostSequence()
            ));
            dropped = true;
        }

        holdSlot(items.bucket);
        con.sendPacket(new PlayerInteractItemC2SPacket(
            Hand.MAIN_HAND,
            nextGhostSequence(),
            dropped ? useYaw : lockedYaw,
            dropped ? usePitch : lockedPitch
        ));

        if (serverSlot == items.trident) holdSlot(items.trident == 0 ? 1 : 0);

        holdSlot(items.trident);
        tBurstSent++;
        dbg("trident: burst, " + (planDirect ? "water on a real block" : "fake block at y " + planCarpetY));
    }

    private void push(float yaw, float pitch) {
        ClientPlayNetworkHandler con = mc.getNetworkHandler();
        if (con == null || items == null) return;

        if (useTrick.get() && items.useItem >= 0) {
            holdSlot(items.useItem);
            con.sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, nextGhostSequence(), yaw, pitch));
            holdSlot(items.trident);
        }

        con.sendPacket(new PlayerActionC2SPacket(PlayerActionC2SPacket.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
        float strength = EnchantmentHelper.getTridentSpinAttackStrength(
            mc.player.getInventory().getStack(items.trident), mc.player);
        float yawRad = yaw * (float) (Math.PI / 180.0);
        float pitchRad = pitch * (float) (Math.PI / 180.0);
        float pitchCos = OldTrig.cos(pitchRad);
        float x = -OldTrig.sin(yawRad) * pitchCos;
        float yy = -OldTrig.sin(pitchRad);
        float z = OldTrig.cos(yawRad) * pitchCos;
        float multiplier = strength / (float) Math.sqrt(x * x + yy * yy + z * z);
        double vyAdd = mc.player.verticalCollision ? 0.0 : (double) yy * multiplier;
        mc.player.addVelocity(x * multiplier, vyAdd, z * multiplier);
        lastPushTick = ticks;
        lastPushMs = System.currentTimeMillis();
        tPushLanded++;
        dbg(String.format(
            "trident: push %.2f at y %.3f, %.1f b/s",
            strength,
            mc.player.getY(),
            mc.player.getVelocity().horizontalLength() * 20.0
        ));
    }

    private double riptideBoost() {
        int slot = items != null ? items.trident : pickTrident();
        if (slot < 0) return 60.0;

        float best = EnchantmentHelper.getTridentSpinAttackStrength(mc.player.getInventory().getStack(slot), mc.player);
        return best > 0.0F ? best * 20.0F : 60.0;
    }

    private int pickTrident() {
        PlayerInventory inv = mc.player.getInventory();
        int best = -1;
        float bestStrength = 0.0F;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(Items.TRIDENT)) {
                float strength = EnchantmentHelper.getTridentSpinAttackStrength(stack, mc.player);
                if (strength > bestStrength) {
                    bestStrength = strength;
                    best = i;
                }
            }
        }

        return best;
    }

    private boolean fakeBlockItem(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem item) {
            return !stack.isOf(Items.WATER_BUCKET)
                && item.getBlock().getDefaultState().isFullCube(mc.world, BlockPos.ORIGIN);
        }
        return false;
    }

    private Items_ findItems() {
        PlayerInventory inv = mc.player.getInventory();
        int trident = pickTrident();
        int bucket = -1;
        int useItem = -1;
        int block = -1;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isOf(Items.TRIDENT)) {
                if (stack.isOf(Items.WATER_BUCKET)) {
                    bucket = i;
                } else if (useItem < 0
                    && (stack.isOf(Items.SPYGLASS) || stack.isOf(Items.SHIELD) || stack.isOf(Items.GOAT_HORN))) {
                    useItem = i;
                } else if (block < 0 && fakeBlockItem(stack)) {
                    block = i;
                }
            }
        }

        if (trident < 0) {
            why("no Riptide trident in the hotbar");
            return null;
        } else if (useTrick.get() && useItem < 0) {
            why("no spyglass or shield in the hotbar (for the start-use trick)");
            return null;
        } else if (bucket < 0) {
            why("no water bucket in the hotbar");
            return null;
        } else {
            return new Items_(trident, bucket, useItem, block);
        }
    }

    private void markSure(long ms) {
        if (ms > lastSureMs) lastSureMs = ms;
    }

    private double ticksSinceSure(long now) {
        return (now - lastSureMs) / 50.0;
    }

    private void resetFloatTracker() {
        long now = System.currentTimeMillis();
        sentFloating = true;
        dipStarted = false;
        sentDipRun = 0;
        lastSentY = Double.NaN;
        lastMoveSentMs = lastSureMs = now;
        groundNearSinceMs = -1L;
    }

    private void trackSentMove(PlayerMoveC2SPacket packet) {
        long now = System.currentTimeMillis();
        boolean due = sentFloating && ticksSinceSure(now) >= DUE_TICKS;
        double dy = 0.0;

        if (packet.changesPosition()) {
            double y = packet.getY(lastSentY);
            if (!Double.isNaN(lastSentY)) dy = y - lastSentY;
            lastSentY = y;
        }

        double x = packet.getX(mc.player.getX());
        double yy = Double.isNaN(lastSentY) ? mc.player.getY() : lastSentY;
        double z = packet.getZ(mc.player.getZ());

        if (!(dy < DIP_COUNTS) && !realBlocksAround(x, yy, z)) {
            if (!sentFloating && now - lastMoveSentMs >= 100L) markSure(lastMoveSentMs);
            sentDipRun = 0;
            sentFloating = true;
            dipStarted = false;
        } else {
            sentDipRun++;
            if (sentDipRun == 1 && due) dipStarted = true;
            if (sentDipRun >= 2) {
                markSure(now);
                dipStarted = false;
            }
            sentFloating = false;
        }

        if (realGroundWithin(x, yy, z, 1.5)) {
            if (groundNearSinceMs < 0L) {
                groundNearSinceMs = now;
            } else if (now - groundNearSinceMs >= 1600L) {
                markSure(now - 1600L);
            }
        } else {
            groundNearSinceMs = -1L;
        }

        lastMoveSentMs = now;
    }

    private boolean realBlocksAround(double x, double y, double z) {
        int x0 = MathHelper.floor(x - 0.3625);
        int x1 = MathHelper.floor(x + 0.3625);
        int z0 = MathHelper.floor(z - 0.3625);
        int z1 = MathHelper.floor(z + 0.3625);
        int y0 = MathHelper.floor(y - 0.6125);
        int y1 = MathHelper.floor(y + 1.8625);
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int bx = x0; bx <= x1; bx++) {
            for (int by = y0; by <= y1; by++) {
                for (int bz = z0; bz <= z1; bz++) {
                    pos.set(bx, by, bz);
                    if (!mc.world.getBlockState(pos).isAir()) return true;
                }
            }
        }
        return false;
    }

    private boolean realGroundWithin(double x, double y, double z, double depth) {
        int x0 = MathHelper.floor(x - 0.3);
        int x1 = MathHelper.floor(x + 0.3);
        int z0 = MathHelper.floor(z - 0.3);
        int z1 = MathHelper.floor(z + 0.3);
        int y0 = MathHelper.floor(y - depth - 1.0);
        int y1 = MathHelper.floor(y);
        BlockPos.Mutable pos = new BlockPos.Mutable();

        for (int bx = x0; bx <= x1; bx++) {
            for (int bz = z0; bz <= z1; bz++) {
                for (int by = y1; by >= y0; by--) {
                    pos.set(bx, by, bz);
                    BlockState state = mc.world.getBlockState(pos);
                    if (!state.isAir()) {
                        VoxelShape shape = state.getCollisionShape(mc.world, pos);
                        if (!shape.isEmpty()) {
                            double top = by + shape.getMax(Direction.Axis.Y);
                            if (top <= y + 1.0E-6 && top >= y - depth) return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean antiFloatDue() {
        long now = System.currentTimeMillis();
        return sentFloating
            ? ticksSinceSure(now) >= DUE_TICKS
            : dipStarted && sentDipRun == 1 && now - lastMoveSentMs < 100L;
    }

    private boolean pushReady(double speed) {
        return pushReady(speed, 0L);
    }

    private boolean pushReady(double speed, long leadMs) {
        int backoff = setbackStreak >= 3 ? 40 : 3;
        return ticks - lastPushTick >= MIN_PUSH_TICKS
            && System.currentTimeMillis() - lastPushMs >= MIN_PUSH_MS - leadMs
            && ticks - lastSetbackTick > backoff
            && ticks != hoverDropTick
            && chunksAhead();
    }

    private boolean chunksAhead() {
        if (mc.player == null || mc.world == null) return false;

        Vec3d v = mc.player.getVelocity();
        double len = v.horizontalLength();
        double ahead = MathHelper.clamp(len * 16.0, 24.0, 48.0);
        if (!chunkLoadedAt(mc.player.getX(), mc.player.getZ())) return paceCoast();

        if (len > 0.001) {
            double ux = v.x / len;
            double uz = v.z / len;
            if (!chunkLoadedAt(mc.player.getX() + ux * ahead * 0.5, mc.player.getZ() + uz * ahead * 0.5)
                || !chunkLoadedAt(mc.player.getX() + ux * ahead, mc.player.getZ() + uz * ahead)) {
                return paceCoast();
            }
        }
        return true;
    }

    private boolean chunkLoadedAt(double x, double z) {
        return mc.world.getChunkManager().isChunkLoaded(MathHelper.floor(x) >> 4, MathHelper.floor(z) >> 4);
    }

    private boolean paceCoast() {
        if (ticks - chunkPaceWarnTick >= 40) {
            chunkPaceWarnTick = ticks;
            dbg("trident: pacing - chunks ahead not loaded, coasting until they stream in");
        }
        return false;
    }

    private double speedCap() {
        return maxSpeed.get() >= NO_LIMIT ? Double.POSITIVE_INFINITY : maxSpeed.get() / 20.0;
    }

    private boolean underCap(double hs) {
        return hs <= speedCap() + 1.0E-6;
    }

    private boolean paperWindowOk(long aheadMs) {
        long since = System.currentTimeMillis() + aheadMs - windowStart;
        return since < 220L || since >= 420L;
    }

    private static boolean inWaterBand(double y) {
        double over = y - Math.floor(y - 1.889);
        return over >= 1.895 && over < 2.09;
    }

    private boolean levelLookClear() {
        Vec3d eye = mc.player.getEyePos();
        Vec3d end = eye.add(Vec3d.fromPolar(lockedPitch, lockedYaw).multiply(6.0));
        BlockHitResult hit = mc.world.raycast(new RaycastContext(
            eye, end, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.SOURCE_ONLY, mc.player));
        return hit.getType() == HitResult.Type.MISS || why("a block in front of you (the bucket could really place)");
    }

    private double vyStar(double y, double speed) {
        if (climbing > 0) return 0.6;
        if (climbing < 0) return -0.8;

        double e = target - y;
        return e >= 0.0
            ? Math.min(0.6, Math.min(Math.sqrt(0.12 * e), 0.5 * e))
            : -Math.min(0.8, Math.min(Math.sqrt(0.5 * -e), 0.5 * -e));
    }

    private double cost(double vx, double vy, double vz, boolean vertical) {
        double sp = Math.hypot(tvx, tvz);
        double ex = tvx - vx;
        double ez = tvz - vz;
        double along;
        double across;

        if (sp > 1.0E-9) {
            double ux = tvx / sp;
            double uz = tvz / sp;
            along = ex * ux + ez * uz;
            across = -ex * uz + ez * ux;
        } else {
            along = Math.hypot(ex, ez);
            across = 0.0;
        }

        double slow = Math.max(0.0, 1.5 - Math.hypot(vx, vz));
        double c = 4.0 * across * across + (along > 0.0 ? 1.5 * along * along : 0.0) + 50.0 * slow * slow;
        if (vertical) c += 4.0 * (tvy - vy) * (tvy - vy);
        return c;
    }

    private float glideYaw(double vx, double vz) {
        double hs = Math.hypot(vx, vz);
        double floor = hs * 0.96;
        float best = 0.0F;
        double bestCost = Double.MAX_VALUE;

        for (int pass = 0; pass < 2; pass++) {
            float from = pass == 0 ? 0.0F : best - 1.0F;
            float step = pass == 0 ? 1.0F : 0.05F;
            int count = pass == 0 ? 360 : 41;

            for (int i = 0; i < count; i++) {
                float yaw = from + i * step;
                double r = Math.toRadians(yaw);
                double nx = 0.99 * (0.9 * vx + 0.1 * hs * -Math.sin(r));
                double nz = 0.99 * (0.9 * vz + 0.1 * hs * Math.cos(r));
                if (!(Math.hypot(nx, nz) < floor - 1.0E-9)) {
                    double c = cost(nx, 0.0, nz, false);
                    if (c < bestCost) {
                        bestCost = c;
                        best = yaw;
                    }
                }
            }
        }
        return best;
    }

    private float pitchFor(double vx, double vy, double vz, float yaw, double want) {
        float best = 0.0F;
        double bestErr = Double.MAX_VALUE;

        for (int i = 0; i <= 600; i++) {
            float pitch = -60.0F + i * 0.25F;
            glide(vx, vy, vz, yaw, pitch, gv2);
            double err = (gv2[1] - want) * (gv2[1] - want) + 1.0E-7 * Math.abs(pitch);
            if (err < bestErr) {
                bestErr = err;
                best = pitch;
            }
        }
        return best;
    }

    private double bestPush(double vx, double vy, double vz, boolean up) {
        double bestCost = Double.MAX_VALUE;

        for (float pitch : PUSH_PITCHES) {
            if (!(pitch < SMALL_TILT) || up) {
                for (int pass = 0; pass < 2; pass++) {
                    if (pass != 1 || pitch == bestPitch) {
                        float from = pass == 0 ? 0.0F : bestYaw - 1.0F;
                        float step = pass == 0 ? 1.0F : 0.1F;
                        int count = pass == 0 ? 360 : 21;

                        for (int i = 0; i < count; i++) {
                            float yaw = from + i * step;
                            glide(vx + pushX(yaw, pitch), vy + pushY(pitch), vz + pushZ(yaw, pitch), yaw, pitch, gv2);
                            if (!(gv2[1] < -0.8)) {
                                double c = cost(gv2[0], gv2[1], gv2[2], true);
                                if (c < bestCost) {
                                    bestCost = c;
                                    bestYaw = yaw;
                                    bestPitch = pitch;
                                }
                            }
                        }
                    }
                }
            }
        }
        return bestCost;
    }

    private double pushX(float yaw, float pitch) {
        return -Math.sin(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)) * pushStrength;
    }

    private double pushY(float pitch) {
        return -Math.sin(Math.toRadians(pitch)) * pushStrength;
    }

    private double pushZ(float yaw, float pitch) {
        return Math.cos(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)) * pushStrength;
    }

    private float bandSeekPitch(Vec3d m, double y, float yaw) {
        float best = Float.NaN;
        double bestOff = Double.MAX_VALUE;

        for (int k = MathHelper.floor(y) - 3; k <= MathHelper.floor(y) + 4; k++) {
            double want = (k + 0.995 - y + 0.0784) / 1.98;
            if (!(Math.abs(want - tvy) >= bestOff)) {
                float pitch = pitchFor(m.x, m.y, m.z, yaw, want);
                glide(m.x, m.y, m.z, yaw, pitch, gv2);
                if (Math.abs(gv2[1] - want) < 0.04) {
                    bestOff = Math.abs(want - tvy);
                    best = pitch;
                }
            }
        }
        return best;
    }

    private static void glide(double vx, double vy, double vz, float yaw, float pitch, double[] out) {
        double pr = Math.toRadians(pitch);
        double yr = Math.toRadians(yaw);
        double lx = -Math.sin(yr) * Math.cos(pr);
        double lz = Math.cos(yr) * Math.cos(pr);
        double hl = Math.sqrt(lx * lx + lz * lz);
        double hs = Math.sqrt(vx * vx + vz * vz);
        double cp = Math.cos(pr) * Math.cos(pr);
        vy += 0.08 * (-1.0 + cp * 0.75);
        if (vy < 0.0 && hl > 0.0) {
            double d = vy * -0.1 * cp;
            vx += lx * d / hl;
            vy += d;
            vz += lz * d / hl;
        }

        if (pr < 0.0 && hl > 0.0) {
            double d = hs * -Math.sin(pr) * 0.04;
            vx -= lx * d / hl;
            vy += d * 3.2;
            vz -= lz * d / hl;
        }

        if (hl > 0.0) {
            vx += (lx / hl * hs - vx) * 0.1;
            vz += (lz / hl * hs - vz) * 0.1;
        }

        out[0] = vx * 0.99;
        out[1] = vy * 0.98;
        out[2] = vz * 0.99;
    }

    private static Vec3d glideStep(Vec3d v, float yaw, float pitch) {
        double pr = Math.toRadians(pitch);
        Vec3d look = Vec3d.fromPolar(pitch, yaw);
        double hl = Math.sqrt(look.x * look.x + look.z * look.z);
        double hs = v.horizontalLength();
        double cp = Math.cos(pr);
        cp = cp * cp * Math.min(1.0, look.length() / 0.4);
        v = v.add(0.0, 0.08 * (-1.0 + cp * 0.75), 0.0);
        if (v.y < 0.0 && hl > 0.0) {
            double d = v.y * -0.1 * cp;
            v = v.add(look.x * d / hl, d, look.z * d / hl);
        }

        if (pr < 0.0 && hl > 0.0) {
            double d = hs * -Math.sin(pr) * 0.04;
            v = v.add(-look.x * d / hl, d * 3.2, -look.z * d / hl);
        }

        if (hl > 0.0) {
            v = v.add((look.x / hl * hs - v.x) * 0.1, 0.0, (look.z / hl * hs - v.z) * 0.1);
        }

        return v.multiply(0.99, 0.98, 0.99);
    }

    private static float flightYaw(Vec3d v, float near) {
        if (v.horizontalLength() < 0.3) return near;

        float off = MathHelper.wrapDegrees(velYaw(v.x, v.z) - near);
        return Math.abs(off) > 90.0F ? near : near + off;
    }

    private static float flightPitch(Vec3d v) {
        double hs = v.horizontalLength();
        return hs < 0.3 ? 0.0F : (float) MathHelper.clamp(-Math.toDegrees(Math.atan2(v.y, hs)), -35.0, 0.0);
    }

    private float climbPushPitch(double vy) {
        double vyAtPush = (vy - 0.08) * 0.98;
        double sin = MathHelper.clamp((1.0 - vyAtPush) / (riptideBoost() / 20.0), 0.0, Math.sin(Math.toRadians(35.0)));
        return (float) (-Math.toDegrees(Math.asin(sin)));
    }

    private float aimPush(Vec3d v, float dirYaw, float pitch, boolean turn) {
        double strength = riptideBoost() / 20.0;
        float best = dirYaw;
        double bestCost = Double.MAX_VALUE;

        for (int pass = 0; pass < 2; pass++) {
            float from = pass == 0 ? dirYaw - 180.0F : best - 1.0F;
            float step = pass == 0 ? 1.0F : 0.1F;
            int count = pass == 0 ? 360 : 21;

            for (int i = 0; i < count; i++) {
                float yaw = from + i * step;
                Vec3d after = glideStep(v.add(pushVector(yaw, pitch, strength)), yaw, pitch);
                double spd = after.horizontalLength();
                double err = Math.abs(MathHelper.wrapDegrees(velYaw(after.x, after.z) - dirYaw));
                double speedCost = turn && constantPush.get() ? -15.0 * spd : -3.0 * spd;
                double c = err + 80.0 * Math.max(0.0, 1.5 - spd) + speedCost;
                if (c < bestCost) {
                    bestCost = c;
                    best = yaw;
                    lastAimSpeed = spd;
                }
            }
        }

        return dirYaw + MathHelper.wrapDegrees(best - dirYaw);
    }

    private static float velYaw(double x, double z) {
        return (float) Math.toDegrees(Math.atan2(-x, z));
    }

    private boolean pushPathClear(Vec3d v, float yaw, float pitch) {
        Vec3d after = v.add(pushVector(yaw, pitch, riptideBoost() / 20.0));
        double len = after.length();
        if (len < 0.001) return true;

        Vec3d dir = after.multiply(1.0 / len);
        double dist = len * 20.0 + 4.0;
        var box = mc.player.getBoundingBox();
        double cx = (box.minX + box.maxX) / 2.0;
        double cz = (box.minZ + box.maxZ) / 2.0;

        for (double fy : new double[]{box.minY + 0.05, box.maxY - 0.05}) {
            Vec3d from = new Vec3d(cx, fy, cz);
            BlockHitResult hit = mc.world.raycast(new RaycastContext(
                from, from.add(dir.multiply(dist)),
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player));
            if (hit.getType() != HitResult.Type.MISS) return false;
        }
        return true;
    }

    private static Vec3d pushVector(float yaw, float pitch, double strength) {
        double y = Math.toRadians(yaw);
        double p = Math.toRadians(pitch);
        return new Vec3d(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p)).multiply(strength);
    }

    private record Items_(int trident, int bucket, int useItem, int block) {}

    private static final class OldTrig {
        private static final float[] TABLE = new float[65536];

        private OldTrig() {}

        static float sin(float value) {
            return TABLE[(int) (value * 10430.378F) & 65535];
        }

        static float cos(float value) {
            return TABLE[(int) (value * 10430.378F + 16384.0F) & 65535];
        }

        static {
            for (int i = 0; i < 65536; i++) {
                TABLE[i] = (float) Math.sin(i * Math.PI * 2.0 / 65536.0);
            }
        }
    }

    public enum PushSteering {
        Smart,
        Elytra,
        Aimed
    }
}
