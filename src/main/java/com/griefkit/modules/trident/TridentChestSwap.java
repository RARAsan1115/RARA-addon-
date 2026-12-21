package com.griefkit.modules.trident;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.util.Hand;

import java.util.ArrayDeque;

/**
 * Chest-swap helper for {@link Trident}.
 *
 * <p>A trimmed, self-contained port of OpenBep's {@code ChestSwapGlide}. The
 * elytra is swapped for a chestplate between riptide bursts and put back for the
 * glide restart, so it never loses durability. The client-side glide is held
 * alive by {@code TridentClientPlayerEntityMixin} while the elytra is off.</p>
 *
 * <p>The original also carries a full inventory-reconciliation ledger; this port
 * uses the plain right-click equip path the vanilla client uses, which is enough
 * for the swap itself.</p>
 */
public final class TridentChestSwap {
    private static TridentChestSwap INSTANCE;

    private static final ArrayDeque<Integer> HELD_PONGS = new ArrayDeque<>();
    private static Object pongOwner;
    private static long pongUntil;

    private boolean engaged;
    private int pairSlot = -1;
    private int ticks;
    private int syncTick;
    private boolean warnedNoPlate;
    private int bursts;

    public TridentChestSwap() {
        INSTANCE = this;
        MeteorClient.EVENT_BUS.subscribe(this);
    }

    public static TridentChestSwap instance() {
        return INSTANCE;
    }

    public boolean isEngaged() {
        return engaged;
    }

    public int bursts() {
        return bursts;
    }

    public static boolean holdsGlideClear() {
        return INSTANCE != null && INSTANCE.engaged;
    }

    public static boolean onGlideClearApplied() {
        return holdsGlideClear();
    }

    @EventHandler(priority = 200)
    private void onReceive(PacketEvent.Receive event) {
        if (pongOwner == null) return;
        if (System.currentTimeMillis() >= pongUntil) {
            flushHeldPongs();
            return;
        }
        if (event.packet instanceof CommonPingS2CPacket ping) {
            HELD_PONGS.addLast(ping.getParameter());
            event.cancel();
        }
    }

    @EventHandler
    private void onGameLeft(GameLeftEvent event) {
        engaged = false;
        pairSlot = -1;
        HELD_PONGS.clear();
        pongOwner = null;
        pongUntil = 0L;
    }

    public static void holdPongsFor(Object owner, long ms) {
        pongOwner = owner;
        pongUntil = System.currentTimeMillis() + ms;
    }

    public static void releasePongs(Object owner) {
        if (pongOwner == owner) {
            flushHeldPongs();
            pongOwner = null;
            pongUntil = 0L;
        }
    }

    private static void flushHeldPongs() {
        if (MeteorClient.mc.getNetworkHandler() == null) {
            HELD_PONGS.clear();
            return;
        }
        while (!HELD_PONGS.isEmpty()) {
            MeteorClient.mc.getNetworkHandler().sendPacket(new CommonPongC2SPacket(HELD_PONGS.removeFirst()));
        }
    }

    public void tick(boolean armed, int intervalTicks) {
        if (MeteorClient.mc.player == null || MeteorClient.mc.world == null) {
            engaged = false;
            return;
        }

        ticks++;
        if (pongOwner != null && System.currentTimeMillis() >= pongUntil) {
            flushHeldPongs();
            pongOwner = null;
        }

        if (!armed) {
            if (engaged) restore();
            return;
        }

        if (MeteorClient.mc.player.isOnGround() || MeteorClient.mc.player.isTouchingWater()) {
            if (engaged) restore();
            return;
        }

        if (!engaged) {
            if (!isGlider(chestStack())) return;

            int plate = findChestplate();
            if (plate < 0) {
                if (!warnedNoPlate) {
                    warnedNoPlate = true;
                }
                return;
            }

            pairSlot = plate;
            sendStartGlide();
            equipFromSlot(pairSlot);
            engaged = true;
            syncTick = ticks;
            bursts++;
            return;
        }

        // Keep the client-side glide alive even though the chestplate is worn.
        if (!MeteorClient.mc.player.isGliding()) {
            MeteorClient.mc.player.startGliding();
        }

        if (ticks - syncTick >= Math.max(4, intervalTicks)) {
            if (pairSlot >= 0 && pairSlot < 9 && isGlider(MeteorClient.mc.player.getInventory().getStack(pairSlot))) {
                equipFromSlot(pairSlot);
            }
            sendStartGlide();
            if (pairSlot >= 0 && pairSlot < 9 && isGlider(chestStack())) {
                equipFromSlot(pairSlot);
            }
            syncTick = ticks;
            bursts++;
        }
    }

    public void reset() {
        if (engaged) restore();
        engaged = false;
        pairSlot = -1;
        HELD_PONGS.clear();
    }

    private void restore() {
        if (MeteorClient.mc.player != null) {
            if (pairSlot >= 0 && pairSlot < 9 && isGlider(MeteorClient.mc.player.getInventory().getStack(pairSlot))) {
                equipFromSlot(pairSlot);
                sendStartGlide();
            }
        }
        engaged = false;
        pairSlot = -1;
    }

    private static ItemStack chestStack() {
        if (MeteorClient.mc.player == null) return ItemStack.EMPTY;
        return MeteorClient.mc.player.getEquippedStack(EquipmentSlot.CHEST);
    }

    private static boolean isGlider(ItemStack stack) {
        return stack != null && stack.isOf(Items.ELYTRA);
    }

    private int findChestplate() {
        PlayerInventory inv = MeteorClient.mc.player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty() || stack.isOf(Items.ELYTRA)) continue;
            EquippableComponent eq = stack.get(DataComponentTypes.EQUIPPABLE);
            if (eq != null && eq.slot() == EquipmentSlot.CHEST) return i;
        }
        return -1;
    }

    private void equipFromSlot(int hotbar) {
        if (MeteorClient.mc.player == null || MeteorClient.mc.interactionManager == null) return;
        if (hotbar < 0 || hotbar > 8) return;

        PlayerInventory inv = MeteorClient.mc.player.getInventory();
        int previous = inv.getSelectedSlot();
        if (previous != hotbar) {
            inv.setSelectedSlot(hotbar);
            if (MeteorClient.mc.getNetworkHandler() != null) {
                MeteorClient.mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(hotbar));
            }
        }

        MeteorClient.mc.interactionManager.interactItem(MeteorClient.mc.player, Hand.MAIN_HAND);

        if (previous != hotbar) {
            inv.setSelectedSlot(previous);
            if (MeteorClient.mc.getNetworkHandler() != null) {
                MeteorClient.mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(previous));
            }
        }
    }

    private static void sendStartGlide() {
        if (MeteorClient.mc.player == null || MeteorClient.mc.getNetworkHandler() == null) return;
        if (MeteorClient.mc.player.isOnGround()) return;
        MeteorClient.mc
            .getNetworkHandler()
            .sendPacket(new ClientCommandC2SPacket(MeteorClient.mc.player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
        if (!MeteorClient.mc.player.isGliding()) MeteorClient.mc.player.startGliding();
    }
}
