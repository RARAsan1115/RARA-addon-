package com.griefkit.utils.combat;

import com.griefkit.utils.entity.EntityUtil;
import com.griefkit.utils.rotation.Rotation;
import com.griefkit.utils.world.BlockUtil;
import com.google.common.collect.Lists;
import meteordevelopment.meteorclient.systems.friends.Friends;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class CombatUtil {
    public static BlockPos modifyPos;
    public static BlockState modifyBlockState = Blocks.AIR.getDefaultState();

    public static List<PlayerEntity> getEnemies(double range) {
        List<PlayerEntity> list = new ArrayList<>();
        if (mc.world == null) return list;
        for (AbstractClientPlayerEntity player : Lists.newArrayList(mc.world.getPlayers())) {
            if (!isValid(player, range)) continue;
            list.add(player);
        }
        return list;
    }

    public static boolean isValid(Entity entity, double range) {
        if (mc.player == null) return false;
        Vec3d playerPos = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        Vec3d entityPos = new Vec3d(entity.getX(), entity.getY(), entity.getZ());
        boolean invalid = entity == null || !entity.isAlive() || entity.equals(mc.player) || entity instanceof PlayerEntity player && Friends.get().isFriend(player) || playerPos.distanceTo(entityPos) > range;
        return !invalid;
    }

    public static boolean isValid(Entity entity) {
        if (mc.player == null) return false;
        boolean invalid = entity == null || !entity.isAlive() || entity.equals(mc.player) || entity instanceof PlayerEntity player && Friends.get().isFriend(player);
        return !invalid;
    }

    public static PlayerEntity getClosestEnemy(double distance) {
        PlayerEntity closest = null;
        if (mc.player == null) return null;
        Vec3d playerPos = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());

        for (PlayerEntity player : getEnemies(distance)) {
            if (closest == null) {
                closest = player;
                continue;
            }

            Vec3d closestPos = new Vec3d(closest.getX(), closest.getY(), closest.getZ());
            Vec3d playerTargetPos = new Vec3d(player.getX(), player.getY(), player.getZ());

            if (!(playerPos.squaredDistanceTo(playerTargetPos) < playerPos.squaredDistanceTo(closestPos))) continue;

            closest = player;
        }
        return closest;
    }

    public static void attackCrystal(BlockPos pos, boolean rotate, boolean eatingPause) {
        attackCrystal(new Box(pos), rotate, eatingPause);
    }

    public static void attackCrystal(Box box, boolean rotate, boolean eatingPause) {
        for (EndCrystalEntity entity : BlockUtil.getEndCrystals(box)) {
            attackCrystal(entity, rotate, eatingPause);
        }
    }

    public static void attackCrystal(Entity crystal, boolean rotate, boolean usingPause) {
        if (mc.player == null) return;
        if (usingPause && mc.player.isUsingItem())
            return;
        if (crystal != null) {
            if (rotate) Rotation.snapAt(new Vec3d(crystal.getX(), crystal.getY() + 0.25, crystal.getZ()));
            mc.interactionManager.attackEntity(mc.player, crystal);
            //? if >=1.21.11 {
            mc.player.resetTicksSinceLastAttack();
            //?} else {
            /*mc.player.resetLastAttackedTicks();
            *///?}
            EntityUtil.attackSwingHand();
            if (rotate) {
                Rotation.snapBack();
            }
        }
    }
}
