package com.griefkit.modules;

import meteordevelopment.meteorclient.systems.modules.Categories;
import com.griefkit.helpers.ContainerAutoOpener;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.BlockPos;

public class ShulkerDumper extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    private final Setting<Boolean> shulkerBoxes = sgGeneral.add(new BoolSetting.Builder()
        .name("shulker-boxes")
        .description("Dump items from Shulker Boxes.")
        .defaultValue(true)
        .build());

    private final Setting<Boolean> chests = sgGeneral.add(new BoolSetting.Builder()
        .name("chests")
        .description("Dump items from Chests and Trapped Chests.")
        .defaultValue(false)
        .build());

    private final Setting<Boolean> barrels = sgGeneral.add(new BoolSetting.Builder()
        .name("barrels")
        .description("Dump items from Barrels.")
        .defaultValue(false)
        .build());

    private final Setting<Boolean> enderChests = sgGeneral.add(new BoolSetting.Builder()
        .name("ender-chests")
        .description("Dump items from Ender Chests.")
        .defaultValue(false)
        .build());

    private final Setting<Integer> range = sgGeneral.add(new IntSetting.Builder()
        .name("range")
        .description("Range to detect container blocks.")
        .defaultValue(5)
        .sliderRange(1, 10)
        .build());

    private final Setting<Boolean> oneTick = sgGeneral.add(new BoolSetting.Builder()
        .name("1-tick")
        .description("Instantly drop all items in 1 tick.")
        .defaultValue(false)
        .build());

    private final Setting<Integer> delay = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("Ticks delay between dropping items when 1-tick is disabled.")
        .defaultValue(2)
        .sliderRange(1, 10)
        .visible(() -> !oneTick.get())
        .build());

    private int timer = 0;
    private final ContainerAutoOpener opener = new ContainerAutoOpener();

    public ShulkerDumper() {
        super(Categories.Combat, "shulker-dumper", "Automatically opens and dumps nearby shulker boxes, chests, barrels, or ender chests.");
    }

    @Override
    public void onActivate() {
        resetState();
    }

    @Override
    public void onDeactivate() {
        resetState();
    }

    private void resetState() {
        timer = 0;
        opener.reset();
    }

    private boolean isTargetBlock(Block block) {
        if (block instanceof ShulkerBoxBlock && shulkerBoxes.get()) return true;
        if ((block instanceof ChestBlock || block instanceof TrappedChestBlock) && chests.get()) return true;
        if (block instanceof BarrelBlock && barrels.get()) return true;
        if (block instanceof EnderChestBlock && enderChests.get()) return true;
        return false;
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (event.packet instanceof PlayerInteractBlockC2SPacket packet && mc.player != null) {
            opener.trackPlacedOnPacketSend(mc, packet, this::isTargetBlock);
        }
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        // Shared ShulkerDumper opening engine: placement/friend tracking,
        // retrying the current target and picking the next unprocessed target.
        opener.tick(mc, range.get(), this::isTargetBlock, true);

        ScreenHandler handler = mc.player.currentScreenHandler;
        boolean isContainerOpen = handler != null && handler != mc.player.playerScreenHandler;
        if (!isContainerOpen) return;

        int containerSize = handler.slots.size() - 36;
        if (containerSize != 27 && containerSize != 54) return;

        BlockPos target = opener.getTargetContainer();
        if (target == null) {
            target = opener.findNearbyOrLookedTarget(mc, range.get(), this::isTargetBlock);
            if (target != null) opener.setTargetContainer(target);
        }

        // Never dump containers we placed ourselves or that were protected by nearby friends.
        if (target != null && opener.isProtected(target)) {
            mc.player.closeHandledScreen();
            opener.clearTarget();
            return;
        }

        if (oneTick.get()) {
            for (int i = 0; i < containerSize; i++) {
                ItemStack stack = handler.getSlot(i).getStack();
                if (!stack.isEmpty()) {
                    mc.interactionManager.clickSlot(handler.syncId, i, 1, SlotActionType.THROW, mc.player);
                }
            }
            mc.player.closeHandledScreen();
            opener.markProcessed(target);
            opener.clearTarget();
            return;
        }

        if (timer < delay.get()) {
            timer++;
            return;
        }
        timer = 0;

        boolean droppedSomething = false;
        for (int i = 0; i < containerSize; i++) {
            ItemStack stack = handler.getSlot(i).getStack();
            if (!stack.isEmpty()) {
                mc.interactionManager.clickSlot(handler.syncId, i, 1, SlotActionType.THROW, mc.player);
                droppedSomething = true;
                break;
            }
        }

        if (!droppedSomething) {
            mc.player.closeHandledScreen();
            opener.markProcessed(target);
            opener.clearTarget();
        }
    }
}
