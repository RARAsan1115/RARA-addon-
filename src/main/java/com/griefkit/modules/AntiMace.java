package com.griefkit.modules;



import meteordevelopment.meteorclient.systems.modules.Categories;

import com.griefkit.mixin.ClientWorldAccessor;

import meteordevelopment.meteorclient.events.world.TickEvent;

import meteordevelopment.meteorclient.settings.DoubleSetting;

import meteordevelopment.meteorclient.settings.Setting;

import meteordevelopment.meteorclient.settings.SettingGroup;

import meteordevelopment.meteorclient.systems.modules.Module;

import meteordevelopment.meteorclient.utils.player.InvUtils;

import meteordevelopment.orbit.EventHandler;

import net.minecraft.entity.player.PlayerEntity;

import net.minecraft.item.BlockItem;

import net.minecraft.item.ItemStack;

import net.minecraft.item.Items;

import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;

import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;

import net.minecraft.util.Hand;

import net.minecraft.util.hit.BlockHitResult;

import net.minecraft.util.math.BlockPos;

import net.minecraft.util.math.Direction;

import net.minecraft.util.math.Vec3d;



import java.util.ArrayList;

import java.util.List;



public class AntiMace extends Module {

    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();



    private final Setting<Double> triggerHeight = sgGeneral.add(new DoubleSetting.Builder()

        .name("trigger-height")

        .description("Enemy height difference threshold to trigger placement.")

        .defaultValue(3.0)

        .min(1.0)

        .sliderMax(15.0)

        .build());



    private final Setting<Double> enemyRange = sgGeneral.add(new DoubleSetting.Builder()

        .name("enemy-range")

        .description("Horizontal range to search for elevated enemies.")

        .defaultValue(10.0)

        .min(2.0)

        .sliderMax(15.0)

        .build());



// 設定名を「range」に変更し、直感的に分かりやすくしました

    private final Setting<Double> range = sgGeneral.add(new DoubleSetting.Builder()

        .name("range")

        .description("Max range from player towards the enemy to place blocks.")

        .defaultValue(5.0)

        .min(1.0)

        .sliderMax(6.0)

        .build());



    public AntiMace() {

        super(Categories.Combat, "anti-mace", "Instantly places a cluster of obsidian blocks at max range to prevent ghost blocks.");

    }



    @EventHandler

    private void onTick(TickEvent.Pre event) {

        if (mc.player == null || mc.world == null) return;



        PlayerEntity target = findMaceThreat();

        if (target == null) return;



        int obsidianSlot = findObsidianSlot();

        if (obsidianSlot == -1) return;



// 画像のようなまとまった形（塊）になるように、複数枚のブロックを同時に配置してゴーストを防ぐ

        int placedCount = 0;

        for (BlockPos pos : getBlockingPositions(target)) {

            if (pos != null && mc.world.getBlockState(pos).isReplaceable()) {

                placeBlockSilently(pos, obsidianSlot);

                placedCount++;

                if (placedCount >= 3) break; // 1Tickに最大3個置いて塊を作る

            }

        }

    }



    private PlayerEntity findMaceThreat() {

        PlayerEntity threat = null;

        double minDistance = Double.MAX_VALUE;



        for (PlayerEntity player : mc.world.getPlayers()) {

            if (player == mc.player || player.isSpectator()) continue;



            double hDist = Math.hypot(player.getX() - mc.player.getX(), player.getZ() - mc.player.getZ());

            double yDiff = player.getY() - mc.player.getY();



            if (yDiff >= triggerHeight.get() && hDist <= enemyRange.get()) {

                if (hDist < minDistance) {

                    minDistance = hDist;

                    threat = player;

                }

            }

        }

        return threat;

    }



// 敵の方向・レンジ（range設定）の最大地点を基準に、画像のような塊（まとまった立体的な形）のポジションを生成

    private BlockPos[] getBlockingPositions(PlayerEntity target) {

        Vec3d playerEyes = mc.player.getEyePos();



        double dx = target.getX() - mc.player.getX();

        double dy = target.getY() - playerEyes.getY();

        double dz = target.getZ() - mc.player.getZ();

        double totalDist = Math.hypot(dx, Math.hypot(dy, dz));



        List<BlockPos> positions = new ArrayList<>();



        if (totalDist < 1.0E-4) {

            BlockPos base = mc.player.getBlockPos().up(3);

            positions.add(base);

            positions.add(base.north());

            positions.add(base.up(1));

            return positions.toArray(new BlockPos[0]);

        }



        double nx = dx / totalDist;

        double ny = dy / totalDist;

        double nz = dz / totalDist;



// 設定された range の距離だけ伸ばした先の中心座標を計算

        double dist = Math.min(range.get(), totalDist);



        double targetX = mc.player.getX() + nx * dist;

        double targetY = playerEyes.getY() + ny * dist;

        double targetZ = mc.player.getZ() + nz * dist;



        BlockPos center = new BlockPos((int) Math.floor(targetX), (int) Math.floor(targetY), (int) Math.floor(targetZ));



// 画像のような「まとまった塊（ブロックの塊）」の形になるよう周辺の座標を複数追加

        positions.add(center); // 中心

        positions.add(center.up(1)); // 上

        positions.add(center.down(1)); // 下

        positions.add(center.north()); // 北

        positions.add(center.south()); // 南

        positions.add(center.east()); // 東

        positions.add(center.west()); // 西



        return positions.toArray(new BlockPos[0]);

    }



    private int findObsidianSlot() {

        for (int i = 0; i < 9; i++) {

            ItemStack stack = mc.player.getInventory().getStack(i);

            if (!stack.isEmpty() && stack.getItem() == Items.OBSIDIAN) {

                return i;

            }

        }

        return -1;

    }



    private void placeBlockSilently(BlockPos pos, int slot) {

        try {

            InvUtils.swap(slot, true);

            ItemStack heldStack = mc.player.getInventory().getStack(slot);



            Vec3d hitVec = Vec3d.ofCenter(pos);

            BlockHitResult bhr = new BlockHitResult(hitVec, Direction.UP, pos, false);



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

// ゴーストブロック化を防ぐため、クライアント側のワールドに即時反映＆ステータスを確実に同期

                mc.world.setBlockState(pos, bi.getBlock().getDefaultState(), 3);

            }



            InvUtils.swapBack();

        } catch (Exception ignored) {}

    }

}
