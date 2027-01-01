package com.griefkit.modules;

import meteordevelopment.meteorclient.systems.modules.Categories;
import com.griefkit.mixin.ClientWorldAccessor;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.item.BlockItem; // ★ ここを修正（net.minecraft.block -> net.minecraft.item）
import net.minecraft.block.BlockState;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AntiRegear extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Double> range = sgGeneral.add(new DoubleSetting.Builder()
        .name("range")
        .description("シュルカーボックスを監視・ブロックする最大距離")
        .defaultValue(4.5)
        .min(1.0)
        .sliderMax(6.0)
        .build()
    );

    private final Setting<Boolean> blockFacingDirection = sgGeneral.add(new BoolSetting.Builder()
        .name("block-facing-direction")
        .description("シュルカーが開く方向（facing方向）にブロックを置いて塞ぐ")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> blockAbove = sgGeneral.add(new BoolSetting.Builder()
        .name("block-above")
        .description("シュルカーが上向きの時などに真上を塞ぐ")
        .defaultValue(true)
        .build()
    );

    // 自分が置いたシュルカーボックスの座標と有効期限（ミリ秒）
    private final Map<BlockPos, Long> myPlacedShulkers = new HashMap<>();

    // 自分が直近でブロック設置やインタラクトを行ったタイムスタンプ
    private long lastInteractTime = 0;

    public AntiRegear() {
        super(Categories.Combat, "anti-regear", "敵のシュルカーの開く方向をブロックし、自分の設置は除外します。");
    }

    @Override
    public void onActivate() {
        myPlacedShulkers.clear();
        lastInteractTime = 0;
    }

    @Override
    public void onDeactivate() {
        myPlacedShulkers.clear();
        lastInteractTime = 0;
    }

    @EventHandler
    private void onPacketSendPacket(meteordevelopment.meteorclient.events.packets.PacketEvent.Send event) {
        if (mc.player == null || mc.world == null) return;

        if (event.packet instanceof PlayerInteractBlockC2SPacket || event.packet instanceof PlayerActionC2SPacket) {
            lastInteractTime = System.currentTimeMillis();

            if (event.packet instanceof PlayerInteractBlockC2SPacket packet) {
                ItemStack stack = mc.player.getStackInHand(packet.getHand());
                if (stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock) {
                    BlockHitResult hit = packet.getBlockHitResult();
                    BlockPos placedPos = hit.getBlockPos().offset(hit.getSide());
                    long expire = System.currentTimeMillis() + 4000;
                    myPlacedShulkers.put(placedPos.toImmutable(), expire);
                    myPlacedShulkers.put(hit.getBlockPos().toImmutable(), expire);
                }
            }
        }
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mc.player.networkHandler == null) return;

        boolean holdingShulker = isHoldingShulker();
        long now = System.currentTimeMillis();

        if (mc.options.useKey.isPressed() && holdingShulker) {
            lastInteractTime = now;
            if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos targetPos = hit.getBlockPos().offset(hit.getSide());
                long expire = now + 4000;
                myPlacedShulkers.put(targetPos.toImmutable(), expire);
                myPlacedShulkers.put(hit.getBlockPos().toImmutable(), expire);
            }
        }

        myPlacedShulkers.entrySet().removeIf(entry -> entry.getValue() < now);

        BlockPos playerPos = mc.player.getBlockPos();
        int r = (int) Math.ceil(range.get());

        for (BlockPos pos : BlockPos.iterate(playerPos.add(-r, -r, -r), playerPos.add(r, r, r))) {
            BlockState state = mc.world.getBlockState(pos);

            if (state.getBlock() instanceof ShulkerBoxBlock) {
                BlockPos immutablePos = pos.toImmutable();

                if (holdingShulker || (now - lastInteractTime < 800)) {
                    myPlacedShulkers.put(immutablePos, now + 4000);
                }

                if (myPlacedShulkers.containsKey(immutablePos)) {
                    continue;
                }

                BlockPos targetPos = null;
                boolean isHorizontal = false;
                Direction facing = com.griefkit.utils.CompatUtils.getFacingOrNull(state);
                if (facing != null) {
                    isHorizontal = (facing.getAxis() != Direction.Axis.Y);
                }

                if (isHorizontal) {
                    BlockPos facingPos = pos.offset(facing);
                    if (mc.world.getBlockState(facingPos).isReplaceable()) {
                        targetPos = facingPos;
                    }
                } else {
                    if (blockFacingDirection.get() && facing != null) {
                        BlockPos facingPos = pos.offset(facing);
                        if (mc.world.getBlockState(facingPos).isReplaceable()) {
                            targetPos = facingPos;
                        }
                    }
                    if (targetPos == null && blockAbove.get()) {
                        BlockPos abovePos = pos.up();
                        if (mc.world.getBlockState(abovePos).isReplaceable()) {
                            targetPos = abovePos;
                        }
                    }
                }

                if (targetPos != null) {
                    if (mc.player.squaredDistanceTo(targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5) <= range.get() * range.get()) {
                        int blockSlot = findBlockSlot();
                        if (blockSlot != -1) {
                            placeBlockAirPlaceStyle(targetPos, blockSlot);
                            break;
                        }
                    }
                }
            }
        }
    }

    private boolean isHoldingShulker() {
        if (mc.player == null) return false;
        ItemStack mainStack = mc.player.getMainHandStack();
        ItemStack offStack = mc.player.getOffHandStack();
        return (mainStack.getItem() instanceof BlockItem bi1 && bi1.getBlock() instanceof ShulkerBoxBlock) ||
            (offStack.getItem() instanceof BlockItem bi2 && bi2.getBlock() instanceof ShulkerBoxBlock);
    }

    private void placeBlockAirPlaceStyle(BlockPos pos, int slot) {
        try {
            InvUtils.swap(slot, true);

            ItemStack heldStack = mc.player.getInventory().getStack(slot);
            if (!(heldStack.getItem() instanceof BlockItem)) {
                InvUtils.swapBack();
                return;
            }

            Vec3d hitVec = Vec3d.ofCenter(pos);
            BlockHitResult bhr = new BlockHitResult(hitVec, Direction.DOWN, pos, false);

            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));

            int seq = ((ClientWorldAccessor) mc.world).griefkit$getPendingUpdateManager()
                .incrementSequence().getSequence();

            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(
                Hand.OFF_HAND, bhr, seq));

            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));

            mc.player.swingHand(Hand.MAIN_HAND);

            if (heldStack.getItem() instanceof BlockItem bi) {
                mc.world.setBlockState(pos, bi.getBlock().getDefaultState(), 3);
            }

            InvUtils.swapBack();
        } catch (Exception ignored) {}
    }

    private int findBlockSlot() {
        int fallbackSlot = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.OBSIDIAN) {
                return i;
            }
            if (fallbackSlot == -1 && stack.getItem() instanceof BlockItem) {
                fallbackSlot = i;
            }
        }
        return fallbackSlot;
    }
}
