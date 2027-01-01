/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.events.world.TickEvent$Pre
 *  meteordevelopment.meteorclient.settings.BoolSetting$Builder
 *  meteordevelopment.meteorclient.settings.EnumSetting$Builder
 *  meteordevelopment.meteorclient.settings.IntSetting$Builder
 *  meteordevelopment.meteorclient.settings.Setting
 *  meteordevelopment.meteorclient.settings.SettingGroup
 *  meteordevelopment.meteorclient.systems.modules.Module
 *  meteordevelopment.orbit.EventHandler
 *  net.minecraft.block.Blocks
 *  net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.util.Hand
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.Vec3i
 */
package com.griefkit.modules;

import meteordevelopment.meteorclient.systems.modules.Categories;
import com.griefkit.utils.DetonovaInventorySlots;
import com.griefkit.utils.DetonovaSupplyAlerts;
import com.griefkit.utils.Hotbar;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public class Detonova
extends Module {
    private final SettingGroup sgAlerts;
    private final Setting<Boolean> flightOnly;
    private final Setting<PlacementMode> mode;
    private final Setting<Integer> delay;
    private final Setting<InventoryMode> inventoryMode;
    private final Setting<Integer> tntSlot;
    private final Setting<Integer> igniterSlot;
    private final Setting<Boolean> supplyAlertsEnabled;
    private final Setting<Integer> lowTnt;
    private final Setting<Integer> lowCharges;
    private final Setting<Integer> lowDurability;
    private static final Predicate<ItemStack> TNT = stack -> stack.isOf(Items.TNT);
    private static final Predicate<ItemStack> IGNITER = stack -> stack.isOf(Items.FLINT_AND_STEEL) || stack.isOf(Items.FIRE_CHARGE);
    private int cooldown;
    private String lastWarning;
    private BlockPos pendingTnt;
    private ClientWorld pendingWorld;
    private boolean ignitionSent;
    private int ignitionWait;
    private final DetonovaSupplyAlerts supplyAlerts;
    private ClientWorld alertWorld;

    public Detonova() {
        super(Categories.World, "bomber", "Automatically air-places and lights TNT beneath you.");
        this.sgAlerts = this.settings.createGroup("Supply Alerts");
        this.flightOnly = this.settings.getDefaultGroup().add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("flight-only")).description("Only place new TNT while gliding with an elytra.")).defaultValue(false)).build());
        this.mode = this.settings.getDefaultGroup().add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("placement-mode")).description("Place every tick or use a custom interval.")).defaultValue(PlacementMode.OneTick)).onChanged(value -> {
            this.cooldown = 0;
        })).build());
        this.delay = this.settings.getDefaultGroup().add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("delay-ticks")).description("Ticks between placement attempts in timer mode.")).defaultValue(20)).min(1).sliderMax(200).visible(() -> this.mode.get() == PlacementMode.Timer)).onChanged(value -> {
            this.cooldown = 0;
        })).build());
        this.inventoryMode = this.settings.getDefaultGroup().add((Setting)((EnumSetting.Builder)((EnumSetting.Builder)((EnumSetting.Builder)new EnumSetting.Builder().name("inventory-mode")).description("Use only the hotbar, replenish it, or temporarily swap items from inventory.")).defaultValue(InventoryMode.HotbarOnly)).build());
        this.tntSlot = this.settings.getDefaultGroup().add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("tnt-hotbar-slot")).description("Hotbar slot used when TNT must be taken from inventory.")).defaultValue(8)).min(1).max(9).sliderRange(1, 9).visible(() -> this.inventoryMode.get() != InventoryMode.HotbarOnly)).build());
        this.igniterSlot = this.settings.getDefaultGroup().add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("igniter-hotbar-slot")).description("Hotbar slot used when an igniter must be taken from inventory.")).defaultValue(9)).min(1).max(9).sliderRange(1, 9).visible(() -> this.inventoryMode.get() != InventoryMode.HotbarOnly)).build());
        this.supplyAlertsEnabled = this.sgAlerts.add((Setting)((BoolSetting.Builder)((BoolSetting.Builder)((BoolSetting.Builder)new BoolSetting.Builder().name("enabled")).description("Warn once when usable supplies fall to the configured thresholds.")).defaultValue(true)).build());
        this.lowTnt = this.sgAlerts.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("tnt-threshold")).description("Warn when usable TNT is at or below this count.")).defaultValue(16)).min(0).sliderMax(256).visible(() -> this.supplyAlertsEnabled.get())).build());
        this.lowCharges = this.sgAlerts.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("fire-charge-threshold")).description("Warn when available fire charges are at or below this count.")).defaultValue(8)).min(0).sliderMax(64).visible(() -> this.supplyAlertsEnabled.get())).build());
        this.lowDurability = this.sgAlerts.add((Setting)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)((IntSetting.Builder)new IntSetting.Builder().name("flint-durability-percent")).description("Warn when the selected flint and steel is at or below this durability percentage.")).defaultValue(10)).min(0).max(100).sliderRange(0, 100).visible(() -> this.supplyAlertsEnabled.get())).build());
        this.supplyAlerts = new DetonovaSupplyAlerts();
    }

    public void onActivate() {
        this.cooldown = 0;
        this.lastWarning = null;
        this.pendingTnt = null;
        this.pendingWorld = null;
        this.ignitionSent = false;
        this.ignitionWait = 0;
        this.supplyAlerts.reset();
        this.alertWorld = null;
    }

    public void onDeactivate() {
        if (this.pendingTnt != null) {
            this.warning("TNT may be unlit at %s.", new Object[]{this.pendingTnt.toShortString()});
        }
        this.pendingTnt = null;
        this.pendingWorld = null;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (this.mc.player == null || this.mc.world == null || this.mc.interactionManager == null) {
            return;
        }
        if (this.alertWorld != this.mc.world) {
            this.supplyAlerts.reset();
            this.alertWorld = this.mc.world;
        }
        this.updateSupplyAlerts();
        if (this.cooldown > 0) {
            --this.cooldown;
        }
        if (this.pendingTnt != null && !this.lightPendingTnt()) {
            return;
        }
        if (this.cooldown > 0) {
            return;
        }
        if (((Boolean)this.flightOnly.get()).booleanValue() && !this.mc.player.isGliding()) {
            return;
        }
        if (this.mc.player.isSneaking()) {
            return;
        }
        if (!this.canUse(TNT, IGNITER, (Integer)this.tntSlot.get() - 1, "TNT") || !this.canUse(IGNITER, TNT, (Integer)this.igniterSlot.get() - 1, "flint and steel or fire charge")) {
            return;
        }
        if (this.inventoryMode.get() == InventoryMode.AutoReplenish && Hotbar.first(TNT) < 0 && Hotbar.first(IGNITER) < 0 && ((Integer)this.tntSlot.get()).equals(this.igniterSlot.get())) {
            this.warnOnce("Choose different TNT and igniter slots for auto-replenish.");
            return;
        }
        BlockPos pos = this.mc.player.getBlockPos().down();
        if (!this.mc.world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4) || !this.mc.world.getBlockState(pos).isReplaceable()) {
            return;
        }
        this.cooldown = this.mode.get() == PlacementMode.OneTick ? 1 : (Integer)this.delay.get();
        this.useItem(TNT, IGNITER, (Integer)this.tntSlot.get() - 1, "TNT", () -> {
            BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter((Vec3i)pos), Direction.UP, pos, false);
            if (this.mc.interactionManager.interactBlock(this.mc.player, Hand.MAIN_HAND, hit).isAccepted()) {
                this.mc.player.swingHand(Hand.MAIN_HAND);
                this.pendingTnt = pos;
                this.pendingWorld = this.mc.world;
                this.ignitionSent = false;
                this.lastWarning = null;
                return true;
            }
            this.warnOnce("TNT placement was rejected locally.");
            return false;
        });
        if (this.pendingTnt != null) {
            this.lightPendingTnt();
        }
    }

    private boolean lightPendingTnt() {
        if (this.pendingWorld != this.mc.world) {
            this.warnOnce("World changed before the placed TNT could be lit.");
            this.pendingTnt = null;
            this.pendingWorld = null;
            this.ignitionSent = false;
            return false;
        }
        BlockPos pos = this.pendingTnt;
        if (!this.mc.world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) {
            this.warnOnce("Placed TNT is in an unloaded chunk; return to light it.");
            return false;
        }
        if (!this.mc.world.getBlockState(pos).isOf(Blocks.TNT)) {
            if (!this.ignitionSent) {
                this.warnOnce("Placed TNT is no longer present; placement may have been rejected.");
            }
            this.pendingTnt = null;
            this.pendingWorld = null;
            this.ignitionSent = false;
            return true;
        }
        if (this.ignitionSent && --this.ignitionWait > 0) {
            return false;
        }
        if (this.ignitionSent) {
            this.warnOnce("TNT ignition was not confirmed by the server; retrying.");
            this.ignitionSent = false;
        }
        if (this.mc.player.isSneaking()) {
            this.warnOnce("Stop sneaking to light the placed TNT.");
            return false;
        }
        double reach = this.mc.player.getBlockInteractionRange();
        if (this.mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter((Vec3i)pos)) > reach * reach) {
            this.warnOnce("Placed TNT is out of reach; move closer to light it.");
            return false;
        }
        return this.useItem(IGNITER, TNT, (Integer)this.igniterSlot.get() - 1, "flint and steel or fire charge", () -> {
            BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter((Vec3i)pos).add(0.0, 0.5, 0.0), Direction.UP, pos, false);
            if (!this.mc.interactionManager.interactBlock(this.mc.player, Hand.MAIN_HAND, hit).isAccepted()) {
                this.warnOnce("TNT ignition was rejected locally.");
                return false;
            }
            this.mc.player.swingHand(Hand.MAIN_HAND);
            this.ignitionSent = true;
            this.ignitionWait = 20;
            return false;
        });
    }

    private int findInventory(Predicate<ItemStack> item) {
        for (int i = 9; i < 36; ++i) {
            if (!item.test(this.mc.player.getInventory().getStack(i))) continue;
            return i;
        }
        return -1;
    }

    public SupplySnapshot getSupplySnapshot() {
        ItemStack stack;
        if (this.mc.player == null) {
            return new SupplySnapshot(0, 0, 0, -1.0);
        }
        int tnt = 0;
        int flint = 0;
        int charges = 0;
        int limit = this.inventoryMode.get() == InventoryMode.HotbarOnly ? 9 : 36;
        for (int i = 0; i < limit; ++i) {
            ItemStack stack2 = this.mc.player.getInventory().getStack(i);
            if (stack2.isOf(Items.TNT)) {
                tnt += stack2.getCount();
                continue;
            }
            if (stack2.isOf(Items.FLINT_AND_STEEL)) {
                flint += stack2.getCount();
                continue;
            }
            if (!stack2.isOf(Items.FIRE_CHARGE)) continue;
            charges += stack2.getCount();
        }
        int slot = Hotbar.first(IGNITER);
        if (slot < 0 && limit == 36) {
            slot = this.findInventory(IGNITER);
        }
        double durability = -1.0;
        if (slot >= 0 && (stack = this.mc.player.getInventory().getStack(slot)).isOf(Items.FLINT_AND_STEEL) && stack.isDamageable() && stack.getMaxDamage() > 0) {
            durability = 100.0 * (double)(stack.getMaxDamage() - stack.getDamage()) / (double)stack.getMaxDamage();
        }
        return new SupplySnapshot(tnt, flint, charges, durability);
    }

    public int getLowTntThreshold() {
        return (Integer)this.lowTnt.get();
    }

    public int getLowChargeThreshold() {
        return (Integer)this.lowCharges.get();
    }

    public int getLowDurabilityThreshold() {
        return (Integer)this.lowDurability.get();
    }

    private void updateSupplyAlerts() {
        if (!((Boolean)this.supplyAlertsEnabled.get()).booleanValue()) {
            this.supplyAlerts.reset();
            return;
        }
        SupplySnapshot supplies = this.getSupplySnapshot();
        for (DetonovaSupplyAlerts.Alert alert : this.supplyAlerts.update(supplies.tnt(), supplies.fireCharges(), supplies.activeFlintPercent(), (Integer)this.lowTnt.get(), (Integer)this.lowCharges.get(), (Integer)this.lowDurability.get())) {
            switch (alert) {
                case TNT: {
                    this.warning("Low TNT: %d available.", new Object[]{supplies.tnt()});
                    break;
                }
                case FireCharges: {
                    this.warning("Low fire charges: %d available.", new Object[]{supplies.fireCharges()});
                    break;
                }
                case FlintDurability: {
                    this.warning("Flint and steel durability is low: %.1f%%.", new Object[]{supplies.activeFlintPercent()});
                }
            }
        }
    }

    private boolean canUse(Predicate<ItemStack> item, Predicate<ItemStack> other, int target, String name) {
        if (Hotbar.first(item) >= 0) {
            return true;
        }
        if (this.inventoryMode.get() == InventoryMode.HotbarOnly || this.findInventory(item) < 0) {
            this.warnOnce("No " + name + " found in " + (this.inventoryMode.get() == InventoryMode.HotbarOnly ? "the hotbar." : "the inventory."));
            return false;
        }
        if (this.inventoryMode.get() == InventoryMode.AutoReplenish && other.test(Hotbar.stack(target))) {
            this.warnOnce("The configured hotbar slot contains the other required item.");
            return false;
        }
        if (this.findAccessibleSlot(item, target) == null) {
            this.warnOnce("Cannot access " + name + " from the current screen; move it to the hotbar.");
            return false;
        }
        return true;
    }

    private Slot findAccessibleSlot(Predicate<ItemStack> item, int target) {
        if (this.mc.currentScreen instanceof CreativeInventoryScreen && !this.mc.player.isCreative()) {
            return null;
        }
        ItemStack displaced = Hotbar.stack(target);
        return DetonovaInventorySlots.find(this.inventoryHandler().slots, slot -> slot.inventory == this.mc.player.getInventory() ? slot.getIndex() : -1, slot -> item.test(slot.getStack()) && slot.canTakeItems((PlayerEntity)this.mc.player) && (displaced.isEmpty() || slot.canInsert(displaced) && displaced.getCount() <= slot.getMaxItemCount(displaced)));
    }

    private ScreenHandler inventoryHandler() {
        return this.mc.currentScreen instanceof CreativeInventoryScreen ? this.mc.player.playerScreenHandler : this.mc.player.currentScreenHandler;
    }

    private void swapInventorySlot(ScreenHandler handler, Slot source, int target) {
        if (this.mc.currentScreen instanceof CreativeInventoryScreen) {
            handler.onSlotClick(source.id, target, SlotActionType.SWAP, (PlayerEntity)this.mc.player);
            this.mc.interactionManager.clickCreativeStack(handler.getSlot(source.id).getStack().copy(), source.id);
            this.mc.interactionManager.clickCreativeStack(handler.getSlot(36 + target).getStack().copy(), 36 + target);
        } else {
            this.mc.interactionManager.clickSlot(handler.syncId, source.id, target, SlotActionType.SWAP, (PlayerEntity)this.mc.player);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean useItem(Predicate<ItemStack> item, Predicate<ItemStack> other, int target, String name, BooleanSupplier action) {
        if (!this.canUse(item, other, target, name)) {
            return false;
        }
        int slot = Hotbar.first(item);
        Slot source = null;
        ScreenHandler handler = this.inventoryHandler();
        boolean temporary = false;
        if (slot < 0) {
            source = this.findAccessibleSlot(item, target);
            if (source == null) {
                this.warnOnce("Cannot access " + name + " from the current screen; move it to the hotbar.");
                return false;
            }
            temporary = this.inventoryMode.get() == InventoryMode.SilentInventory;
            this.swapInventorySlot(handler, source, target);
            slot = target;
            if (!item.test(Hotbar.stack(slot))) {
                this.warnOnce("Could not move " + name + " into the hotbar.");
                return false;
            }
        }
        try {
            boolean bl;
            if (!Hotbar.swap(slot)) {
                this.warnOnce("Could not select " + name + " in the hotbar.");
                boolean bl2 = false;
                return bl2;
            }
            try {
                bl = action.getAsBoolean();
            }
            catch (Throwable throwable) {
                Hotbar.restore();
                throw throwable;
            }
            Hotbar.restore();
            return bl;
        }
        finally {
            if (temporary) {
                if (this.inventoryHandler() == handler) {
                    this.swapInventorySlot(handler, source, target);
                } else {
                    this.warning("The screen changed before the temporary inventory swap could be restored.", new Object[0]);
                }
            }
        }
    }

    private void warnOnce(String message) {
        if (message.equals(this.lastWarning)) {
            return;
        }
        this.warning(message, new Object[0]);
        this.lastWarning = message;
    }

    public static enum PlacementMode {
        OneTick,
        Timer;

    }

    public static enum InventoryMode {
        HotbarOnly,
        AutoReplenish,
        SilentInventory;

    }

    public record SupplySnapshot(int tnt, int flintAndSteel, int fireCharges, double activeFlintPercent) {
    }
}

