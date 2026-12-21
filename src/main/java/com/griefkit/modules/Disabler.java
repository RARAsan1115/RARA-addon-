package com.griefkit.modules;

import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.Vec3d;

/**
 * Packet-based flight used as the movement base for {@link MaceKill}.
 *
 * <p>This is a deliberately lightweight port of Christmas Gift's Disabler. The
 * original builds pads, ghost water and edge-riptide state machines; those
 * require wire-level mixins the RARA addon does not ship. This version keeps
 * the observable behaviour MaceKill needs: server-side position is driven by
 * our own movement packets, gravity is ignored and setbacks resync the anchor.</p>
 */
public class Disabler extends Module {
    private static Disabler INSTANCE;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Double> speed = sgGeneral.add(new DoubleSetting.Builder()
        .name("speed")
        .description("Horizontal flight speed in blocks per tick.")
        .defaultValue(0.5)
        .range(0.1, 10.0)
        .sliderRange(0.1, 5.0)
        .build()
    );

    private final Setting<Double> verticalSpeed = sgGeneral.add(new DoubleSetting.Builder()
        .name("vertical-speed")
        .description("Vertical flight speed in blocks per tick.")
        .defaultValue(0.5)
        .range(0.1, 10.0)
        .sliderRange(0.1, 5.0)
        .build()
    );

    private final Setting<Boolean> antiKick = sgGeneral.add(new BoolSetting.Builder()
        .name("anti-kick")
        .description("Sends small downward pulses so the server does not kick for floating.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> antiKickDelay = sgGeneral.add(new IntSetting.Builder()
        .name("anti-kick-delay")
        .description("Ticks between anti-kick pulses.")
        .defaultValue(40)
        .range(1, 60)
        .sliderRange(1, 60)
        .visible(antiKick::get)
        .build()
    );

    private final Setting<Boolean> cancelOnSetback = sgGeneral.add(new BoolSetting.Builder()
        .name("cancel-on-setback")
        .description("Disables the module when the server sends a position correction.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> debug = sgGeneral.add(new BoolSetting.Builder()
        .name("debug")
        .description("Logs flight state changes.")
        .defaultValue(false)
        .build()
    );

    private Vec3d pos = Vec3d.ZERO;
    private Vec3d externalMove = Vec3d.ZERO;
    private boolean hasExternalMove;
    private boolean flying;
    private boolean sending;
    private boolean resyncNextTick;
    private int ticks;
    private int lastAntiKickTick = -100;
    private String state = "Idle";

    public Disabler() {
        super(Categories.Movement, "disabler", "Packet flight base for MaceKill.", "Disabler");
        INSTANCE = this;
    }

    public static Disabler getInstance() {
        return INSTANCE != null && INSTANCE.isActive() ? INSTANCE : null;
    }

    public static boolean isModuleEnabled() {
        return getInstance() != null;
    }

    public static boolean isActivelyFlying() {
        Disabler m = getInstance();
        return m != null && m.flying;
    }

    public static String currentStatus() {
        Disabler m = getInstance();
        return m == null ? null : m.state;
    }

    public static double configuredSpeed() {
        Disabler m = INSTANCE;
        return m == null ? 0.5 : m.speed.get();
    }

    /**
     * Asks the disabler to move by the given offset on the next tick. Used by
     * MaceKill to lift itself above a target without stealing player input.
     */
    public static void submitAutoMaceMove(double dx, double dy, double dz) {
        Disabler m = getInstance();
        if (m == null || !m.flying) return;
        m.externalMove = new Vec3d(dx, dy, dz);
        m.hasExternalMove = true;
    }

    @Override
    public void onActivate() {
        ticks = 0;
        lastAntiKickTick = -100;
        hasExternalMove = false;
        externalMove = Vec3d.ZERO;
        resyncNextTick = true;
        flying = mc.player != null;
        if (mc.player != null) pos = playerPos();
        state = "Flying";
        if (debug.get()) ChatUtils.info("Disabler: enabled");
    }

    @Override
    public void onDeactivate() {
        flying = false;
        hasExternalMove = false;
        state = "Idle";
        if (mc.player != null) {
            mc.player.setVelocity(Vec3d.ZERO);
            mc.player.fallDistance = 0.0f;
            sendPos(mc.player.getX(), mc.player.getY(), mc.player.getZ(), true);
        }
        if (debug.get()) ChatUtils.info("Disabler: disabled");
    }

    @Override
    public String getInfoString() {
        return flying ? state : null;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) {
            flying = false;
            return;
        }

        if (resyncNextTick) {
            resyncNextTick = false;
            pos = playerPos();
            flying = true;
        }

        if (!flying) {
            pos = playerPos();
            flying = true;
            return;
        }

        ticks++;

        double dx;
        double dy;
        double dz;

        if (hasExternalMove) {
            dx = externalMove.x;
            dy = externalMove.y;
            dz = externalMove.z;
            hasExternalMove = false;
            state = "Scripted";
        } else {
            double s = speed.get();
            float yaw = mc.player.getYaw();
            double rad = Math.toRadians(yaw);
            double fx = -Math.sin(rad);
            double fz = Math.cos(rad);
            double rx = -fz;
            double rz = fx;

            int fwd = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
            int side = (mc.options.rightKey.isPressed() ? 1 : 0) - (mc.options.leftKey.isPressed() ? 1 : 0);

            dx = (fx * fwd + rx * side) * s;
            dz = (fz * fwd + rz * side) * s;
            dy = ((mc.options.jumpKey.isPressed() ? 1 : 0) - (mc.options.sneakKey.isPressed() ? 1 : 0)) * verticalSpeed.get();

            state = (fwd != 0 || side != 0 || dy != 0.0) ? "Flying" : "Hovering";
        }

        if (antiKick.get() && dy == 0.0 && ticks - lastAntiKickTick >= antiKickDelay.get()) {
            dy = -0.04;
            lastAntiKickTick = ticks;
        }

        pos = pos.add(dx, dy, dz);
        mc.player.setPosition(pos.x, pos.y, pos.z);
        mc.player.setVelocity(Vec3d.ZERO);
        mc.player.fallDistance = 0.0f;
        sendPos(pos.x, pos.y, pos.z, false);
    }

    @EventHandler
    private void onSend(PacketEvent.Send event) {
        if (sending || !flying) return;
        if (event.packet instanceof PlayerMoveC2SPacket move && move.changesPosition()) {
            event.cancel();
        }
    }

    @EventHandler
    private void onReceive(PacketEvent.Receive event) {
        if (!(event.packet instanceof PlayerPositionLookS2CPacket)) return;

        if (cancelOnSetback.get()) {
            if (debug.get()) ChatUtils.warning("Disabler: setback, disabling");
            state = "Setback";
            toggle();
        } else {
            resyncNextTick = true;
        }
    }

    private Vec3d playerPos() {
        //? if >=1.21.9 {
        return mc.player.getEntityPos();
        //?} else {
        /*return mc.player.getPos();
        *///?}
    }

    private void sendPos(double x, double y, double z, boolean onGround) {
        if (mc.getNetworkHandler() == null) return;

        sending = true;
        try {
            //? if >=1.21.5 {
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, onGround, false));
            //?} else {
            /*mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, onGround));
            *///?}
        } finally {
            sending = false;
        }
    }
}
