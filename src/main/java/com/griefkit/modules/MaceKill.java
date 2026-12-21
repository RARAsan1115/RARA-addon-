package com.griefkit.modules;

import com.griefkit.utils.CompatUtils;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

/**
 * Automated mace smash.
 *
 * <p>Ported from Christmas Gift's {@code MaceKill}. The original drives a full
 * pathfinder/burst controller; this version keeps the workflow: acquire a
 * target, climb above it (through {@link Disabler} when available), drop onto
 * it and attack with a mace. The fine-grained Grim timer/packet budget logic
 * from the original is intentionally omitted.</p>
 */
public class MaceKill extends Module {
    private enum Phase {
        SEARCH,
        LIFT,
        APPROACH,
        STRIKE,
        RETURN
    }

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> autoSwap = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-swap")
        .description("Selects the best mace in your hotbar.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Double> maxRange = sgGeneral.add(new DoubleSetting.Builder()
        .name("max-range")
        .description("Maximum target acquisition range.")
        .defaultValue(36.0)
        .range(3.0, 500.0)
        .sliderRange(3.0, 128.0)
        .build()
    );

    private final Setting<Integer> height = sgGeneral.add(new IntSetting.Builder()
        .name("height")
        .description("How far above the target to climb before dropping.")
        .defaultValue(65)
        .range(10, 170)
        .sliderRange(10, 170)
        .build()
    );

    private final Setting<Boolean> mobs = sgGeneral.add(new BoolSetting.Builder()
        .name("mobs")
        .description("Also targets hostile/passive living entities.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> requireDisabler = sgGeneral.add(new BoolSetting.Builder()
        .name("require-disabler")
        .description("Only climb through the Disabler module. When off, position packets are used directly.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> returnBack = sgGeneral.add(new BoolSetting.Builder()
        .name("return-back")
        .description("Moves back toward your pre-attack position after a strike.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> debug = sgGeneral.add(new BoolSetting.Builder()
        .name("debug")
        .description("Logs phase changes.")
        .defaultValue(false)
        .build()
    );

    private Phase phase = Phase.SEARCH;
    private LivingEntity target;
    private Vec3d origin = Vec3d.ZERO;
    private int ticks;
    private int attackCooldown;
    private String state = "Searching";

    public MaceKill() {
        super(Categories.Combat, "mace-kill", "Automated mace smash using Disabler.", "MaceKill");
    }

    @Override
    public void onActivate() {
        reset();
        state = "Searching";
    }

    @Override
    public void onDeactivate() {
        reset();
    }

    @Override
    public String getInfoString() {
        return state;
    }

    private void reset() {
        phase = Phase.SEARCH;
        target = null;
        ticks = 0;
        attackCooldown = 0;
        state = "Searching";
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.getNetworkHandler() == null) {
            reset();
            return;
        }

        ticks++;
        if (attackCooldown > 0) attackCooldown--;

        if (phase == Phase.RETURN) {
            doReturn();
            return;
        }

        if (!isValid(target)) {
            target = findTarget();
            phase = Phase.SEARCH;
            if (target == null) {
                state = "Searching";
                return;
            }
            origin = playerPos();
            phase = Phase.LIFT;
            setState("Lifting");
        }

        double range = maxRange.get();
        if (mc.player.squaredDistanceTo(target) > range * range) {
            setState("Out of range");
            target = null;
            phase = Phase.SEARCH;
            return;
        }

        if (requireDisabler.get() && !Disabler.isModuleEnabled()) {
            setState("Enable Disabler");
            return;
        }

        int maceSlot = findMace();
        if (maceSlot < 0) {
            setState("Need hotbar Mace");
            return;
        }

        switch (phase) {
            case LIFT -> {
                double goalY = target.getY() + height.get();
                double dy = goalY - mc.player.getY();
                if (dy > 1.0) {
                    if (debug.get()) setState("Lifting " + (int) dy);
                    move(0.0, Math.min(2.0, dy), 0.0);
                    return;
                }
                phase = Phase.APPROACH;
                setState("Approaching");
            }
            case APPROACH -> {
                double dx = target.getX() - mc.player.getX();
                double dz = target.getZ() - mc.player.getZ();
                double horizontal = Math.hypot(dx, dz);
                if (horizontal > 1.0) {
                    double step = Math.min(1.0, horizontal);
                    move(dx / horizontal * step, 0.0, dz / horizontal * step);
                    return;
                }
                phase = Phase.STRIKE;
                setState("Striking");
            }
            case STRIKE -> {
                double dy = (target.getY() + 1.0) - mc.player.getY();
                double dx = target.getX() - mc.player.getX();
                double dz = target.getZ() - mc.player.getZ();
                double horizontal = Math.hypot(dx, dz);

                if (horizontal > 1.0) {
                    double step = Math.min(1.0, horizontal);
                    move(dx / horizontal * step, Math.max(-2.0, Math.min(2.0, dy)), dz / horizontal * step);
                    return;
                }

                if (dy > 0.5) {
                    move(0.0, Math.min(2.0, dy), 0.0);
                    return;
                }

                if (mc.player.squaredDistanceTo(target) > 25.0) {
                    move(0.0, Math.max(-2.0, dy), 0.0);
                    return;
                }

                if (attackCooldown <= 0) {
                    if (autoSwap.get()) swapTo(maceSlot);
                    lookAt(target);
                    mc.interactionManager.attackEntity(mc.player, target);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    attackCooldown = 10;
                    setState("Smashing");
                    phase = returnBack.get() ? Phase.RETURN : Phase.SEARCH;
                    target = null;
                }
            }
            case RETURN -> doReturn();
            case SEARCH -> {
            }
        }
    }

    private void doReturn() {
        double dx = origin.x - mc.player.getX();
        double dy = origin.y - mc.player.getY();
        double dz = origin.z - mc.player.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (distance < 2.0) {
            phase = Phase.SEARCH;
            target = null;
            setState("Searching");
            return;
        }

        double horizontal = Math.hypot(dx, dz);
        double step = Math.min(1.0, horizontal);
        move(horizontal > 1.0e-6 ? dx / horizontal * step : 0.0,
            Math.max(-2.0, Math.min(2.0, dy)),
            horizontal > 1.0e-6 ? dz / horizontal * step : 0.0);
    }

    private void move(double dx, double dy, double dz) {
        if (Disabler.isActivelyFlying()) {
            Disabler.submitAutoMaceMove(dx, dy, dz);
            return;
        }

        double nx = mc.player.getX() + dx;
        double ny = mc.player.getY() + dy;
        double nz = mc.player.getZ() + dz;
        mc.player.setPosition(nx, ny, nz);
        mc.player.fallDistance = 0.0f;
        sendPos(nx, ny, nz);
    }

    private Vec3d playerPos() {
        //? if >=1.21.9 {
        return mc.player.getEntityPos();
        //?} else {
        /*return mc.player.getPos();
        *///?}
    }

    private void sendPos(double x, double y, double z) {
        if (mc.getNetworkHandler() == null) return;
        //? if >=1.21.5 {
        mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false));
        //?} else {
        /*mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false));
        *///?}
    }

    private void lookAt(Entity entity) {
        double dx = entity.getX() - mc.player.getX();
        double dy = entity.getEyeY() - mc.player.getEyeY();
        double dz = entity.getZ() - mc.player.getZ();
        double horizontal = Math.hypot(dx, dz);

        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horizontal));
        mc.player.setYaw(yaw);
        mc.player.setPitch(pitch);
    }

    private boolean isValid(LivingEntity entity) {
        return entity != null
            && entity.isAlive()
            && entity != mc.player
            && mc.world.getEntityById(entity.getId()) != null;
    }

    private LivingEntity findTarget() {
        double range = maxRange.get();
        double best = range * range;
        LivingEntity result = null;

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living)) continue;
            if (living == mc.player || !living.isAlive()) continue;

            if (living instanceof PlayerEntity player) {
                if (Friends.get().isFriend(player)) continue;
            } else if (!mobs.get()) {
                continue;
            }

            double distance = mc.player.squaredDistanceTo(living);
            if (distance > best) continue;
            best = distance;
            result = living;
        }

        return result;
    }

    private int findMace() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.MACE)) return i;
        }
        return -1;
    }

    private void swapTo(int slot) {
        if (slot < 0 || slot > 8) return;
        CompatUtils.setSelectedSlot(mc.player.getInventory(), slot);
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }
    }

    private void setState(String value) {
        state = value;
    }
}
