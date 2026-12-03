package com.griefkit.modules;

import com.griefkit.GriefKit;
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
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;

import java.util.HashSet;
import java.util.Set;

public class ShulkerDumper extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    // 対象コンテナ選択のトグル設定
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

    // エンダーチェスト（Ender Chest）のON/OFF設定
    private final Setting<Boolean> enderChests = sgGeneral.add(new BoolSetting.Builder()
        .name("ender-chests")
        .description("Dump items from Ender Chests.")
        .defaultValue(false)
        .build());

    // 範囲設定
    private final Setting<Integer> range = sgGeneral.add(new IntSetting.Builder()
        .name("range")
        .description("Range to detect container blocks.")
        .defaultValue(5)
        .sliderRange(1, 10)
        .build());

    // 1-tickモード
    private final Setting<Boolean> oneTick = sgGeneral.add(new BoolSetting.Builder()
        .name("1-tick")
        .description("Instantly drop all items in 1 tick.")
        .defaultValue(false)
        .build());

    // 通常時の遅延設定
    private final Setting<Integer> delay = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("Ticks delay between dropping items when 1-tick is disabled.")
        .defaultValue(2)
        .sliderRange(1, 10)
        .visible(() -> !oneTick.get())
        .build());

    private int timer = 0;
    private int openRetryTimer = 0;
    private BlockPos targetContainer = null;
    private final Set<BlockPos> processedContainers = new HashSet<>();
    private final Set<BlockPos> myPlacedContainers = new HashSet<>();

    public ShulkerDumper() {
        super(GriefKit.RARASAN1115, "shulker-dumper", "Automatically opens and dumps nearby shulker boxes, chests, barrels, or ender chests.");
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
        openRetryTimer = 0;
        targetContainer = null;
        processedContainers.clear();
        myPlacedContainers.clear();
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
        if (event.packet instanceof PlayerInteractBlockC2SPacket packet) {
            if (mc.player == null) return;

            ItemStack mainStack = mc.player.getMainHandStack();
            ItemStack offStack = mc.player.getOffHandStack();

            boolean isPlacingTarget = (mainStack.getItem() instanceof BlockItem bi1 && isTargetBlock(bi1.getBlock())) ||
                (offStack.getItem() instanceof BlockItem bi2 && isTargetBlock(bi2.getBlock()));

            if (isPlacingTarget) {
                BlockHitResult hit = packet.getBlockHitResult();
                BlockPos placedPos = hit.getBlockPos().offset(hit.getSide());
                myPlacedContainers.add(placedPos.toImmutable());
                myPlacedContainers.add(hit.getBlockPos().toImmutable());
            }
        }
    }

    private BlockPos findNearbyOrLookedTarget() {
        if (mc.player == null || mc.world == null) return null;

        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            if (isTargetBlock(mc.world.getBlockState(pos).getBlock())) {
                return pos.toImmutable();
            }
        }

        BlockPos playerPos = mc.player.getBlockPos();
        int r = range.get();
        BlockPos closest = null;
        double minDist = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.iterate(playerPos.add(-r, -r, -r), playerPos.add(r, r, r))) {
            BlockState state = mc.world.getBlockState(pos);
            if (isTargetBlock(state.getBlock())) {
                double dist = playerPos.getSquaredDistance(pos);
                if (dist < minDist) {
                    minDist = dist;
                    closest = pos.toImmutable();
                }
            }
        }
        return closest;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        // 1. 自分がキー入力等で設置した場合の追跡
        if (mc.options.useKey.isPressed()) {
            boolean holdingTarget = (mc.player.getMainHandStack().getItem() instanceof BlockItem bi1 && isTargetBlock(bi1.getBlock())) ||
                (mc.player.getOffHandStack().getItem() instanceof BlockItem bi2 && isTargetBlock(bi2.getBlock()));
            if (holdingTarget && mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos targetPos = hit.getBlockPos().offset(hit.getSide());
                myPlacedContainers.add(targetPos.toImmutable());
            }
        }

        // 2. ★ 近く（16ブロック以内）にフレンドが存在する場合、範囲内の対象コンテナをすべて保護リストに追加してスキップする
        boolean friendNearby = false;
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player && Friends.get().isFriend(player)) {
                if (mc.player.squaredDistanceTo(player) <= 256.0) {
                    friendNearby = true;
                    break;
                }
            }
        }

        BlockPos playerPos = mc.player.getBlockPos();
        int r = range.get();

        if (friendNearby) {
            for (BlockPos pos : BlockPos.iterate(playerPos.add(-r, -r, -r), playerPos.add(r, r, r))) {
                BlockState state = mc.world.getBlockState(pos);
                if (isTargetBlock(state.getBlock())) {
                    myPlacedContainers.add(pos.toImmutable());
                }
            }
        }

        ScreenHandler handler = mc.player.currentScreenHandler;
        boolean isContainerOpen = handler != null && handler != mc.player.playerScreenHandler;

        // 3. すでにコンテナの画面が開いている場合の処理
        if (isContainerOpen) {
            int containerSize = handler.slots.size() - 36;
            if (containerSize == 27 || containerSize == 54) {

                if (targetContainer == null) {
                    targetContainer = findNearbyOrLookedTarget();
                }

                // 自分やフレンドが置いた（あるいはフレンドが近くにいて保護された）コンテナの場合は即座に閉じてアイテムを落とさない
                if (targetContainer != null && myPlacedContainers.contains(targetContainer)) {
                    mc.player.closeHandledScreen();
                    targetContainer = null;
                    openRetryTimer = 0;
                    return;
                }

                // 1-tickモード
                if (oneTick.get()) {
                    for (int i = 0; i < containerSize; i++) {
                        ItemStack stack = handler.getSlot(i).getStack();
                        if (!stack.isEmpty()) {
                            mc.interactionManager.clickSlot(handler.syncId, i, 1, SlotActionType.THROW, mc.player);
                        }
                    }
                    mc.player.closeHandledScreen();
                    if (targetContainer != null) processedContainers.add(targetContainer);
                    targetContainer = null;
                    openRetryTimer = 0;
                    return;
                }

                // 通常モード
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
                    if (targetContainer != null) processedContainers.add(targetContainer);
                    targetContainer = null;
                    openRetryTimer = 0;
                }
                return;
            } else {
                return;
            }
        }

        // 4. まだコンテナが開いていない場合：ターゲットに向けてパケット送信
        if (targetContainer != null) {
            BlockState state = mc.world.getBlockState(targetContainer);
            if (!isTargetBlock(state.getBlock())) {
                targetContainer = null;
                openRetryTimer = 0;
                return;
            }

            if (openRetryTimer <= 0) {
                BlockHitResult hitResult = new BlockHitResult(Vec3d.ofCenter(targetContainer), Direction.UP, targetContainer, false);
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);

                openRetryTimer = 4;
            } else {
                openRetryTimer--;
            }
            return;
        }

        // 5. ターゲットがいない場合：範囲内から新しい対象ブロックを探す
        for (BlockPos pos : BlockPos.iterate(playerPos.add(-r, -r, -r), playerPos.add(r, r, r))) {
            if (processedContainers.contains(pos)) continue;
            if (myPlacedContainers.contains(pos)) continue; // 保護対象はスキップ

            BlockState state = mc.world.getBlockState(pos);
            if (isTargetBlock(state.getBlock())) {
                if (mc.player.getBlockPos().getSquaredDistance(pos) <= r * r) {
                    targetContainer = pos.toImmutable();
                    openRetryTimer = 0;
                    break;
                }
            }
        }
    }
}
