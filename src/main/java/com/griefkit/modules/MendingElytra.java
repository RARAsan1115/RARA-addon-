package com.griefkit.modules;

import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/**
 * Rotates elytras so Mending repairs all of them.
 *
 * <p>Inspired by OpenBep's {@code ElytraSwap} (which swaps away from an elytra when its durability
 * gets low), but working the other way around: once the worn elytra is fully repaired (new), this
 * swaps in an elytra that is missing any durability at all, so the next Mending XP repairs that one
 * too. The most damaged elytra is picked first.</p>
 *
 * <p>The swap uses the same three player-inventory clicks as vanilla, in a single tick, so the
 * elytra currently worn ends up in the slot the damaged elytra came from.</p>
 */
public class MendingElytra extends Module {
    private static final int ARMOR_CHEST = 2;
    /** Vanilla elytra durability; only used as the upper bound of the slider. */
    private static final int ELYTRA_MAX_DAMAGE = 432;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> minDamage = sgGeneral.add(new IntSetting.Builder()
        .name("min-damage")
        .description("Only swap to an elytra that is missing at least this much durability. 1 means any damage at all.")
        .defaultValue(1)
        .min(1)
        .max(ELYTRA_MAX_DAMAGE)
        .sliderRange(1, 100)
        .build()
    );

    private final Setting<Integer> swapCooldown = sgGeneral.add(new IntSetting.Builder()
        .name("swap-cooldown")
        .description("Ticks to wait after a swap before checking again.")
        .defaultValue(20)
        .min(0)
        .max(200)
        .sliderRange(0, 100)
        .build()
    );

    private final Setting<Boolean> pauseInInventory = sgGeneral.add(new BoolSetting.Builder()
        .name("pause-in-inventory")
        .description("Don't swap while another container or screen is open.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> pauseWhileGliding = sgGeneral.add(new BoolSetting.Builder()
        .name("pause-while-gliding")
        .description("Wait until you have landed before swapping elytras.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> notify = sgGeneral.add(new BoolSetting.Builder()
        .name("notify")
        .description("Send a chat message when swapping elytras.")
        .defaultValue(true)
        .build()
    );

    private int cooldown;

    public MendingElytra() {
        super(Categories.Player, "MendingElytra",
            "When the worn elytra is fully repaired, swaps in a damaged elytra so Mending repairs it next. Inspired by OpenBep's ElytraSwap.");
    }

    @Override
    public void onActivate() {
        cooldown = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (!mc.player.isAlive() || mc.player.isSpectator()) return;

        if (pauseInInventory.get() && mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        if (pauseWhileGliding.get() && isGliding()) return;

        ItemStack worn = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        // Wait until the worn elytra is new (fully repaired) with Mending.
        if (!worn.isOf(Items.ELYTRA) || worn.getDamage() != 0) return;

        int target = findDamagedElytra();
        if (target < 0) return;

        InvUtils.move().from(target).toArmor(ARMOR_CHEST);

        ItemStack equipped = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        if (!equipped.isOf(Items.ELYTRA) || equipped.getDamage() < minDamage.get()) return;

        cooldown = swapCooldown.get();
        if (notify.get()) {
            info("Swapped in a damaged elytra (%d/%d durability) to mend.",
                equipped.getMaxDamage() - equipped.getDamage(), equipped.getMaxDamage());
        }
    }

    /**
     * Picks the most damaged usable elytra in the main inventory and hotbar.
     *
     * @return inventory slot 0-35, or -1 when every elytra there is already repaired
     */
    private int findDamagedElytra() {
        int bestSlot = -1;
        int bestDamage = minDamage.get() - 1;

        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isOf(Items.ELYTRA)) continue;

            int damage = stack.getDamage();
            if (damage < minDamage.get() || damage >= stack.getMaxDamage()) continue;

            if (damage > bestDamage) {
                bestDamage = damage;
                bestSlot = i;
            }
        }

        return bestSlot;
    }

    private boolean isGliding() {
        //? if >=1.21.6 {
        return mc.player.isGliding();
        //?} else {
        /*return mc.player.isFallFlying();
        *///?}
    }
}
