package com.griefkit.utils;

import com.hunterbuddy.modules.mixin.accessors.PlayerInventoryAccessor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * Small compatibility facade for the metadata helpers used by the ported
 * 1.21.11 modules.
 */
public final class MinecraftCompat {
    private MinecraftCompat() {}

    public static Vec3d position(Entity entity) {
        return new Vec3d(entity.getX(), entity.getY(), entity.getZ());
    }

    public static int selectedSlot(PlayerInventory inventory) {
        return ((PlayerInventoryAccessor) inventory).getSelectedSlot();
    }

    public static int inventorySyncId(InventoryS2CPacket packet) {
        return packet.syncId();
    }

    public static List<ItemStack> inventoryContents(InventoryS2CPacket packet) {
        return packet.contents();
    }
}
