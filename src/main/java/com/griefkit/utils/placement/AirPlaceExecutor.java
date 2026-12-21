package com.griefkit.utils.placement;

import com.griefkit.mixin.ClientWorldAccessor;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

/**
 * Sequenced, silent block placement ported from OpenBep's
 * {@code AirPlaceExecutor}. AntiSpawnSet and SwapManager dependencies are
 * dropped; the material stack is passed in explicitly and the caller handles
 * the server-side slot spoof through {@code SwapSession}.
 */
public final class AirPlaceExecutor {
    private AirPlaceExecutor() {
    }

    public static boolean place(BlockHitResult hit, BlockPos placePos, Hand hand, BlockState predicted, ItemStack heldStack) {
        if (hit.isInsideBlock()) {
            hit = new BlockHitResult(hit.getPos(), hit.getSide(), hit.getBlockPos(), false);
        }

        return silentPlace(hit, placePos, predicted, hand, true, heldStack);
    }

    public static boolean airPlace(BlockHitResult hit, BlockState predicted, ItemStack heldStack) {
        return airPlace(hit, hit.getBlockPos(), predicted, heldStack);
    }

    public static boolean airPlace(BlockHitResult hit, BlockPos placePos, BlockState predicted, ItemStack heldStack) {
        BlockHitResult wireHit = new BlockHitResult(hit.getPos(), hit.getSide(), hit.getBlockPos(), false);
        return silentPlace(wireHit, placePos, predicted, Hand.MAIN_HAND, true, heldStack);
    }

    public static boolean silentPlace(BlockHitResult hit, BlockPos placePos, BlockState predicted, Hand hand, boolean visualSwing, ItemStack heldStack) {
        if (MeteorClient.mc.player == null
            || MeteorClient.mc.world == null
            || MeteorClient.mc.interactionManager == null
            || MeteorClient.mc.getNetworkHandler() == null
            || !MeteorClient.mc.player.isAlive()) {
            return false;
        } else if (!MeteorClient.mc.isOnThread() || Dispatch.INSTANCE.packet != null) {
            return false;
        } else if (!MeteorClient.mc.world.getWorldBorder().contains(hit.getBlockPos())
            || !MeteorClient.mc.world.getWorldBorder().contains(placePos)) {
            return false;
        } else {
            BlockItem item = null;
            ItemPlacementContext context = null;
            if (predicted != null) {
                ItemStack stack = heldStack;
                if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) {
                    return false;
                }

                if (MeteorClient.mc.interactionManager.getCurrentGameMode() == GameMode.SPECTATOR) {
                    return false;
                }

                if (!MeteorClient.mc.player.canModifyBlocks()
                    && !stack.canPlaceOn(new CachedBlockPosition(MeteorClient.mc.world, hit.getBlockPos(), false))) {
                    return false;
                }

                if (!stack.isItemEnabled(MeteorClient.mc.world.getEnabledFeatures())
                    || MeteorClient.mc.player.getItemCooldownManager().isCoolingDown(stack)) {
                    return false;
                }

                context = new PlacementContextSim(
                    MeteorClient.mc.player, hand, stack, hit, PlacementRotation.getServerYaw(), PlacementRotation.getServerPitch()
                );
                if (!context.canPlace()) {
                    return false;
                }

                item = blockItem;
            }

            ClientPlayNetworkHandler connection = MeteorClient.mc.getNetworkHandler();
            Dispatch dispatch = Dispatch.INSTANCE;
            boolean predictedLocally = item == null;

            try {
                try (PendingUpdateManager prediction = ((ClientWorldAccessor) MeteorClient.mc.world).griefkit$getPendingUpdateManager().incrementSequence()) {
                    dispatch.sent = false;
                    dispatch.packet = new PlayerInteractBlockC2SPacket(hand, hit, prediction.getSequence());
                    connection.sendPacket(dispatch.packet);
                    if (!dispatch.sent) {
                        return false;
                    }

                    if (item != null) {
                        predictedLocally = item.place(context).isAccepted();
                    }
                }
            } finally {
                dispatch.packet = null;
                dispatch.sent = false;
            }

            if (!predictedLocally) {
                return true;
            }

            if (visualSwing) {
                MeteorClient.mc.player.swingHand(hand);
            } else {
                connection.sendPacket(new HandSwingC2SPacket(hand));
            }

            return true;
        }
    }

    private static final class Dispatch {
        private static final Dispatch INSTANCE = new Dispatch();
        private PlayerInteractBlockC2SPacket packet;
        private boolean sent;

        private Dispatch() {
            MeteorClient.EVENT_BUS.subscribe(this);
        }

        @EventHandler
        private void onPacketSent(PacketEvent.Send event) {
            if (event.packet == this.packet
                && MeteorClient.mc.getNetworkHandler() != null
                && event.connection == MeteorClient.mc.getNetworkHandler().getConnection()) {
                this.sent = true;
            }
        }
    }
}
