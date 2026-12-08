package com.griefkit.modules;

import com.griefkit.GriefKit;
import com.griefkit.utils.CompatUtils;
import com.griefkit.utils.entity.InventoryUtil;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.Hand;

public class FakeFly extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> autoStart = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-start")
        .description("Starts vanilla elytra gliding when airborne and wearing a usable elytra.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> autoFirework = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-firework")
        .description("Uses a firework rocket while gliding and moving.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> pauseWhileUsing = sgGeneral.add(new BoolSetting.Builder()
        .name("pause-while-using")
        .description("Does not use rockets while the player is using an item.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> inventorySwap = sgGeneral.add(new BoolSetting.Builder()
        .name("inventory-swap")
        .description("Temporarily swaps a rocket from the main inventory into the selected hotbar slot.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> fireworkDelay = sgGeneral.add(new IntSetting.Builder()
        .name("firework-delay")
        .description("Minimum delay between firework uses in milliseconds.")
        .defaultValue(1000)
        .range(0, 3000)
        .sliderRange(0, 3000)
        .build()
    );

    private long lastFireworkTime;

    public FakeFly() {
        super(GriefKit.RARASAN1115, "FakeFly", "Vanilla elytra start and firework boost without mixins.");
    }

    @Override
    public void onActivate() {
        lastFireworkTime = System.currentTimeMillis() - fireworkDelay.get();
    }

    @Override
    public String getInfoString() {
        if (mc.player == null) return null;

        int count = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.FIREWORK_ROCKET)) count += stack.getCount();
        }
        return "Rockets: " + count;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.getNetworkHandler() == null) return;

        ClientPlayerEntity player = mc.player;
        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        boolean hasUsableElytra = chest.isOf(Items.ELYTRA)
            && (!chest.isDamageable() || chest.getDamage() < chest.getMaxDamage() - 1);

        if (autoStart.get() && hasUsableElytra && !isGliding(player) && !player.isOnGround()) {
            player.networkHandler.sendPacket(new ClientCommandC2SPacket(player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
            startGliding(player);
        }

        if (!autoFirework.get() || !isGliding(player)) return;
        if (pauseWhileUsing.get() && player.isUsingItem()) return;
        if (!isMoving() || System.currentTimeMillis() - lastFireworkTime < fireworkDelay.get()) return;
        if (useFirework()) lastFireworkTime = System.currentTimeMillis();
    }

    private boolean useFirework() {
        if (mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) return interact(Hand.OFF_HAND);
        if (mc.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) return interact(Hand.MAIN_HAND);

        int hotbarSlot = InventoryUtil.findItem(Items.FIREWORK_ROCKET);
        if (hotbarSlot != -1) {
            int oldSlot = CompatUtils.getSelectedSlot(mc.player.getInventory());
            InventoryUtil.switchToSlot(hotbarSlot);
            try {
                return interact(Hand.MAIN_HAND);
            } finally {
                InventoryUtil.switchToSlot(oldSlot);
            }
        }

        if (!inventorySwap.get() || mc.currentScreen != null) return false;
        int inventorySlot = InventoryUtil.findItemInventorySlot(Items.FIREWORK_ROCKET);
        if (inventorySlot == -1) return false;

        int oldSlot = CompatUtils.getSelectedSlot(mc.player.getInventory());
        InventoryUtil.inventorySwap(inventorySlot, oldSlot);
        try {
            return interact(Hand.MAIN_HAND);
        } finally {
            InventoryUtil.inventorySwap(inventorySlot, oldSlot);
        }
    }

    private boolean interact(Hand hand) {
        return mc.interactionManager.interactItem(mc.player, hand).isAccepted();
    }

    private boolean isMoving() {
        return mc.options.forwardKey.isPressed()
            || mc.options.backKey.isPressed()
            || mc.options.leftKey.isPressed()
            || mc.options.rightKey.isPressed()
            || mc.options.jumpKey.isPressed()
            || mc.options.sneakKey.isPressed();
    }

    private boolean isGliding(ClientPlayerEntity player) {
        //? if >=1.21.6 {
        return player.isGliding();
        //?} else {
        /*return player.isFallFlying();
        *///?}
    }

    private void startGliding(ClientPlayerEntity player) {
        //? if >=1.21.6 {
        player.startGliding();
        //?} else {
        /*player.startFallFlying();
        *///?}
    }
}
