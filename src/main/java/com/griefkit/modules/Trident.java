package com.griefkit.modules;

import com.griefkit.utils.CompatUtils;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Riptide trident + elytra flight helper.
 *
 * <p>Ported from Christmas Gift's {@code TridentFly}. The original relies on
 * wire-level packet rewriting and ghost-water prediction; this version keeps
 * the user-facing behaviour: automatic take-off, hover, a configurable speed
 * cap and riptide boosts while gliding.</p>
 */
public class Trident extends Module {
    private static final int CHEST_MENU_SLOT = 6;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgFlight = settings.createGroup("Flight");

    private final Setting<Boolean> autoTakeoff = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-takeoff")
        .description("Automatically starts gliding when airborne.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> autoEquip = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-equip")
        .description("Swaps an elytra from your inventory into the chest slot.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> hover = sgGeneral.add(new BoolSetting.Builder()
        .name("hover")
        .description("Holds you in place when no movement keys are pressed.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> maxSpeed = sgGeneral.add(new IntSetting.Builder()
        .name("max-speed")
        .description("Maximum horizontal flight speed in blocks per second (720 = unlimited).")
        .defaultValue(80)
        .range(1, 720)
        .sliderRange(1, 720)
        .build()
    );

    private final Setting<Boolean> verticalControl = sgFlight.add(new BoolSetting.Builder()
        .name("vertical-control")
        .description("Jump/sneak apply vertical velocity while gliding.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> riptideBoost = sgFlight.add(new BoolSetting.Builder()
        .name("riptide-boost")
        .description("Periodically boosts you using a riptide trident in the hotbar.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> boostInterval = sgFlight.add(new IntSetting.Builder()
        .name("boost-interval")
        .description("Ticks between riptide boosts.")
        .defaultValue(8)
        .range(2, 40)
        .sliderRange(2, 20)
        .visible(riptideBoost::get)
        .build()
    );

    private final Setting<Integer> boostStrength = sgFlight.add(new IntSetting.Builder()
        .name("boost-strength")
        .description("Extra client-side velocity per boost (blocks/tick).")
        .defaultValue(2)
        .range(0, 12)
        .sliderRange(0, 8)
        .visible(riptideBoost::get)
        .build()
    );

    private int ticks;
    private int airborneTicks;
    private int lastBoostTick = -100;

    public Trident() {
        super(Categories.Movement, "trident", "Riptide trident + elytra flight.", "Trident");
    }

    @Override
    public void onActivate() {
        ticks = 0;
        airborneTicks = 0;
        lastBoostTick = -100;
    }

    @Override
    public String getInfoString() {
        if (mc.player == null) return null;
        if (!isGliding()) return autoTakeoff.get() ? "taking off" : "not gliding";
        return hover.get() && !anyMovementKey() ? "hover" : String.format("%.0f b/s",
            mc.player.getVelocity().horizontalLength() * 20.0);
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        ticks++;

        if (!isGliding()) {
            airborneTicks = mc.player.isOnGround() ? 0 : airborneTicks + 1;
            if (autoEquip.get()) ensureElytra();
            if (autoTakeoff.get()) attemptTakeoff();
            return;
        }

        if (verticalControl.get()) {
            boolean jump = mc.options.jumpKey.isPressed();
            boolean sneak = mc.options.sneakKey.isPressed();
            if (jump != sneak) {
                mc.player.addVelocity(0.0, jump ? 0.06 : -0.06, 0.0);
            }
        }

        if (hover.get() && !anyMovementKey()) {
            mc.player.setVelocity(Vec3d.ZERO);
            mc.player.fallDistance = 0.0f;
            return;
        }

        clampSpeed();

        if (riptideBoost.get() && ticks - lastBoostTick >= boostInterval.get()) {
            if (boost()) lastBoostTick = ticks;
        }
    }

    private void attemptTakeoff() {
        if (!ensureElytra()) return;

        if (mc.player.isOnGround()) {
            airborneTicks = 0;
            mc.player.jump();
            return;
        }

        if (mc.player.isTouchingWater()) return;
        if (airborneTicks < 2) return;

        //? if >=1.21.6 {
        mc.player.startGliding();
        //?} else {
        /*mc.player.startFallFlying();
        *///?}
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(
                mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
        }
    }

    private boolean boost() {
        int slot = findRiptideTrident();
        if (slot < 0) return false;

        boolean canRiptide = mc.player.isTouchingWaterOrRain();
        if (canRiptide && mc.interactionManager != null) {
            int old = CompatUtils.getSelectedSlot(mc.player.getInventory());
            select(slot);
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            if (mc.getNetworkHandler() != null) {
                mc.getNetworkHandler().sendPacket(new PlayerActionC2SPacket(
                    PlayerActionC2SPacket.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
            }
            select(old);
        }

        ItemStack stack = mc.player.getInventory().getStack(slot);
        float level = EnchantmentHelper.getTridentSpinAttackStrength(stack, mc.player);
        if (level <= 0.0f && !canRiptide) return false;

        double yaw = Math.toRadians(mc.player.getYaw());
        double pitch = Math.toRadians(mc.player.getPitch());
        double x = -Math.sin(yaw) * Math.cos(pitch);
        double y = -Math.sin(pitch);
        double z = Math.cos(yaw) * Math.cos(pitch);

        double strength = Math.max(0, boostStrength.get());
        mc.player.addVelocity(x * strength, y * strength, z * strength);

        return true;
    }

    private void clampSpeed() {
        int limit = maxSpeed.get();
        if (limit >= 720) return;

        double cap = limit / 20.0;
        Vec3d v = mc.player.getVelocity();
        double hs = v.horizontalLength();
        if (hs <= cap || hs <= 1.0e-6) return;

        double k = cap / hs;
        mc.player.setVelocity(new Vec3d(v.x * k, v.y, v.z * k));
    }

    private boolean ensureElytra() {
        if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) return true;
        if (mc.interactionManager == null) return false;

        int found = -1;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ELYTRA)) {
                found = i;
                break;
            }
        }
        if (found < 0) return false;

        int screenSlot = found < 9 ? 36 + found : found;
        int syncId = mc.player.playerScreenHandler.syncId;

        mc.interactionManager.clickSlot(syncId, screenSlot, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(syncId, CHEST_MENU_SLOT, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(syncId, screenSlot, 0, SlotActionType.PICKUP, mc.player);

        return mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
    }

    private int findRiptideTrident() {
        int best = -1;
        float bestLevel = 0.0f;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isOf(Items.TRIDENT)) continue;
            float level = EnchantmentHelper.getTridentSpinAttackStrength(stack, mc.player);
            if (level > bestLevel) {
                bestLevel = level;
                best = i;
            }
        }
        return best;
    }

    private void select(int slot) {
        if (slot < 0 || slot > 8) return;
        CompatUtils.setSelectedSlot(mc.player.getInventory(), slot);
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }
    }

    private boolean anyMovementKey() {
        return mc.options.forwardKey.isPressed()
            || mc.options.backKey.isPressed()
            || mc.options.leftKey.isPressed()
            || mc.options.rightKey.isPressed()
            || mc.options.jumpKey.isPressed()
            || mc.options.sneakKey.isPressed();
    }

    private boolean isGliding() {
        //? if >=1.21.6 {
        return mc.player.isGliding();
        //?} else {
        /*return mc.player.isFallFlying();
        *///?}
    }
}
