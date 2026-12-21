/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.utils.player.InvUtils
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket
 */
package com.griefkit.utils;

import com.hunterbuddy.modules.mixin.accessors.PlayerInventoryAccessor;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;

public final class Hotbar {
    private static final MinecraftClient client = MinecraftClient.getInstance();

    private Hotbar() {
    }

    public static int find(Item item) {
        return Hotbar.find((ItemStack stack) -> stack.isOf(item));
    }

    public static int find(Predicate<ItemStack> predicate) {
        return Hotbar.find(0, 8, predicate);
    }

    public static int find(int first, int last, Predicate<ItemStack> predicate) {
        int start = Math.min(first, last);
        int end = Math.max(first, last);
        for (int slot = start; slot <= end; ++slot) {
            if (!predicate.test(Hotbar.stack(slot))) continue;
            return slot;
        }
        return -1;
    }

    public static int first(Predicate<ItemStack> predicate) {
        int selected = Hotbar.selected();
        if (predicate.test(Hotbar.stack(selected))) {
            return selected;
        }
        for (int slot = 0; slot < 9; ++slot) {
            if (slot == selected || !predicate.test(Hotbar.stack(slot))) continue;
            return slot;
        }
        return -1;
    }

    public static int best(Predicate<ItemStack> predicate, ToIntFunction<ItemStack> score) {
        int slot = -1;
        int best = Integer.MIN_VALUE;
        for (int idx = 0; idx < 9; ++idx) {
            int current;
            ItemStack stack = Hotbar.stack(idx);
            if (!predicate.test(stack) || (current = score.applyAsInt(stack)) <= best) continue;
            best = current;
            slot = idx;
        }
        return slot;
    }

    public static int count(Item item) {
        int count = 0;
        for (int slot = 0; slot < 9; ++slot) {
            ItemStack stack = Hotbar.stack(slot);
            if (!stack.isOf(item)) continue;
            count += stack.getCount();
        }
        return count;
    }

    public static int selected() {
        return ((PlayerInventoryAccessor)Hotbar.client.player.getInventory()).getSelectedSlot();
    }

    public static ItemStack stack(int slot) {
        return Hotbar.client.player.getInventory().getStack(slot);
    }

    public static void set(int slot) {
        ((PlayerInventoryAccessor)Hotbar.client.player.getInventory()).setSelectedSlot(slot);
    }

    public static void sync(int slot) {
        client.getNetworkHandler().sendPacket((Packet)new UpdateSelectedSlotC2SPacket(slot));
    }

    public static void select(int slot) {
        Hotbar.set(slot);
        Hotbar.sync(slot);
    }

    public static boolean swap(int slot) {
        return InvUtils.swap((int)slot, (boolean)true);
    }

    public static void restore() {
        InvUtils.swapBack();
    }
}

