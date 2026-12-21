package com.griefkit.helpers;

import meteordevelopment.meteorclient.systems.friends.Friends;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.Set;

/**
 * Shared container-opening engine extracted from ShulkerDumper.
 *
 * <p>Tracks containers the player placed, containers that were already
 * processed, protects containers while a friend is nearby and sends the
 * interaction packets needed to open the next unprocessed target. Both
 * ShulkerDumper and LootLens' Autoopen setting drive the same state machine so
 * the two features behave consistently.
 */
public final class ContainerAutoOpener {
    public interface TargetCheck {
        boolean isTarget(Block block);
    }

    private final Set<BlockPos> processedContainers = new HashSet<>();
    private final Set<BlockPos> myPlacedContainers = new HashSet<>();
    private BlockPos targetContainer;
    private int openRetryTimer;

    /** Full reset: clears processed history, protected positions and the current target. */
    public void reset() {
        processedContainers.clear();
        myPlacedContainers.clear();
        targetContainer = null;
        openRetryTimer = 0;
    }

    /** Clears the active target (and retry timer) while keeping processed history. */
    public void clearTarget() {
        targetContainer = null;
        openRetryTimer = 0;
    }

    public boolean isProcessed(BlockPos pos) {
        return pos != null && processedContainers.contains(pos);
    }

    public void markProcessed(BlockPos pos) {
        if (pos != null) processedContainers.add(pos.toImmutable());
    }

    public boolean isProtected(BlockPos pos) {
        return pos != null && myPlacedContainers.contains(pos);
    }

    public void protect(BlockPos pos) {
        if (pos != null) myPlacedContainers.add(pos.toImmutable());
    }

    public BlockPos getTargetContainer() {
        return targetContainer;
    }

    public void setTargetContainer(BlockPos pos) {
        targetContainer = pos;
        openRetryTimer = 0;
    }

    public static boolean isContainerScreenOpen(MinecraftClient mc) {
        if (mc.player == null) return false;
        ScreenHandler handler = mc.player.currentScreenHandler;
        return handler != null && handler != mc.player.playerScreenHandler;
    }

    /**
     * Records containers the player places so neither feature immediately
     * opens its own freshly placed storage again. Interacting with an existing
     * target container is ignored even if the held item happens to be a
     * storage block.
     */
    public void trackPlacedOnPacketSend(MinecraftClient mc, PlayerInteractBlockC2SPacket packet, TargetCheck check) {
        if (mc.player == null || mc.world == null) return;

        ItemStack mainStack = mc.player.getMainHandStack();
        ItemStack offStack = mc.player.getOffHandStack();
        boolean isPlacingTarget = (mainStack.getItem() instanceof BlockItem bi1 && check.isTarget(bi1.getBlock()))
            || (offStack.getItem() instanceof BlockItem bi2 && check.isTarget(bi2.getBlock()));
        if (!isPlacingTarget) return;

        BlockHitResult hit = packet.getBlockHitResult();
        BlockPos hitPos = hit.getBlockPos();
        // Opening an existing container while holding a container item is not a placement.
        if (check.isTarget(mc.world.getBlockState(hitPos).getBlock())) return;

        myPlacedContainers.add(hitPos.offset(hit.getSide()).toImmutable());
        myPlacedContainers.add(hitPos.toImmutable());
    }

    /** Used for containers opened without going through the auto opener (manual interaction). */
    public BlockPos findNearbyOrLookedTarget(MinecraftClient mc, int range, TargetCheck check) {
        if (mc.player == null || mc.world == null) return null;

        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            if (check.isTarget(mc.world.getBlockState(pos).getBlock())) {
                return pos.toImmutable();
            }
        }

        BlockPos playerPos = mc.player.getBlockPos();
        BlockPos closest = null;
        double minDist = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.iterate(playerPos.add(-range, -range, -range), playerPos.add(range, range, range))) {
            BlockState state = mc.world.getBlockState(pos);
            if (check.isTarget(state.getBlock())) {
                double dist = playerPos.getSquaredDistance(pos);
                if (dist < minDist) {
                    minDist = dist;
                    closest = pos.toImmutable();
                }
            }
        }
        return closest;
    }

    /**
     * Runs one tick of the ShulkerDumper opening state machine.
     *
     * <p>Handles placement tracking, friend protection, retrying the current
     * target and scanning for a new unprocessed container. While any container
     * screen is open it only tracks/protects and returns so the caller can
     * finish processing the open screen.
     */
    public void tick(MinecraftClient mc, int range, TargetCheck check, boolean protectNearFriends) {
        if (mc.player == null || mc.world == null) return;

        // 1. Track containers placed through the use key.
        if (mc.options.useKey.isPressed()) {
            boolean holdingTarget = (mc.player.getMainHandStack().getItem() instanceof BlockItem bi1 && check.isTarget(bi1.getBlock()))
                || (mc.player.getOffHandStack().getItem() instanceof BlockItem bi2 && check.isTarget(bi2.getBlock()));
            if (holdingTarget && mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos targetPos = hit.getBlockPos().offset(hit.getSide());
                myPlacedContainers.add(targetPos.toImmutable());
            }
        }

        // 2. Protect all nearby containers while a friend is within 16 blocks.
        if (protectNearFriends) {
            boolean friendNearby = false;
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player && Friends.get().isFriend(player)) {
                    if (mc.player.squaredDistanceTo(player) <= 256.0) {
                        friendNearby = true;
                        break;
                    }
                }
            }
            if (friendNearby) {
                BlockPos playerPos = mc.player.getBlockPos();
                for (BlockPos pos : BlockPos.iterate(playerPos.add(-range, -range, -range), playerPos.add(range, range, range))) {
                    BlockState state = mc.world.getBlockState(pos);
                    if (check.isTarget(state.getBlock())) {
                        myPlacedContainers.add(pos.toImmutable());
                    }
                }
            }
        }

        // 3. Wait while a container screen is open.
        if (isContainerScreenOpen(mc)) return;

        // 4. Send an interaction packet for the current target.
        if (targetContainer != null) {
            if (processedContainers.contains(targetContainer) || myPlacedContainers.contains(targetContainer)) {
                clearTarget();
                return;
            }
            BlockState state = mc.world.getBlockState(targetContainer);
            if (!check.isTarget(state.getBlock())) {
                clearTarget();
                return;
            }
            if (openRetryTimer <= 0) {
                BlockHitResult hitResult = new BlockHitResult(Vec3d.ofCenter(targetContainer), Direction.UP, targetContainer, false);
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
                openRetryTimer = 4;
            } else {
                --openRetryTimer;
            }
            return;
        }

        // 5. Find the nearest unprocessed, unprotected target container.
        BlockPos playerPos = mc.player.getBlockPos();
        for (BlockPos pos : BlockPos.iterate(playerPos.add(-range, -range, -range), playerPos.add(range, range, range))) {
            if (processedContainers.contains(pos)) continue;
            if (myPlacedContainers.contains(pos)) continue;

            BlockState state = mc.world.getBlockState(pos);
            if (check.isTarget(state.getBlock())) {
                if (playerPos.getSquaredDistance(pos) <= (double) range * (double) range) {
                    targetContainer = pos.toImmutable();
                    openRetryTimer = 0;
                    break;
                }
            }
        }
    }
}
