// SPDX-License-Identifier: GPL-3.0-or-later

/*
 * This file is part of the Musheor Addon (https://github.com/musheck/musheor-addon).
 * Copyright (c) musheck.
 *
 * Edited and maintained by musheck.
 * Ported to RARA Addon (GriefKit) from Musheor Addon 1.7.3 as "inv-manager" (Player category).
 */

package com.griefkit.modules;

import com.griefkit.utils.CompatUtils;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.player.SlotUtils;
import net.minecraft.block.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.*;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Objects;

import static meteordevelopment.meteorclient.utils.Utils.hasEnchantments;
import static meteordevelopment.meteorclient.utils.Utils.random;

/**
 * Port of Musheor Addon 1.7.3's {@code inventory-manager}, renamed to {@code inv-manager}
 * and moved to the Player category.
 *
 * <p>The original module is both a settings holder for the paver's restock routine and a
 * library of static inventory helpers. The paver ({@code HighwayBuilder}), restock-type and
 * highway-state machinery is not part of this addon, so the restock loop methods that only
 * the paver drove ({@code verifyRestockingType}, {@code restockItemFromShulker},
 * {@code restockShulkerFromEchest}, {@code handlePostRestocking}, ...) are intentionally
 * omitted. All settings and every standalone helper are ported.</p>
 */
public class InvManager extends Module {
    private final SettingGroup sgItems = settings.createGroup("Items");
    private final SettingGroup sgShulkers = settings.createGroup("Shulkers");
    private final SettingGroup sgDelays = settings.createGroup("Delays");
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    /** Musheor's ElytraTweakz default durability threshold (ElytraTweakz is not ported). */
    private static final int ELYTRA_DURABILITY_THRESHOLD = 10;

    public static InvManager INV;

    public final Setting<Integer> toolRestockAmount = sgItems.add(new IntSetting.Builder()
        .name("tool-restock-amount")
        .description("How many pickaxes should be taken on restock when the player runs out.")
        .defaultValue(1)
        .sliderRange(1, 20)
        .build());

    public final Setting<Integer> foodRestockAmount = sgItems.add(new IntSetting.Builder()
        .name("food-restock-amount")
        .description("How many stacks of food should be taken on restock when the player runs out.")
        .defaultValue(1)
        .sliderRange(1, 10)
        .build());

    public final Setting<Integer> materialShulkerRestockAmount = sgShulkers.add(new IntSetting.Builder()
        .name("material-shulker-restock-amount")
        .description("How many shulkers of pavement materials should be taken when performing an enderchest restock.")
        .defaultValue(1)
        .sliderRange(1, 20)
        .build());

    public final Setting<Integer> toolShulkerRestockAmount = sgShulkers.add(new IntSetting.Builder()
        .name("tool-shulker-restock-amount")
        .description("How many shulkers of pickaxes should be taken when performing an enderchest restock.")
        .defaultValue(1)
        .sliderRange(1, 10)
        .build());

    public final Setting<Integer> delayBetweenStealingSlotsSetting = sgDelays.add(new IntSetting.Builder()
        .name("stealing-delay")
        .description("Ticks to wait between stealing slots from a container. 0 steals every matching slot in a single tick.")
        .defaultValue(1)
        .min(0)
        .sliderRange(0, 20)
        .build());

    public final Setting<Integer> delayAfterPlacingContainerSetting = sgDelays.add(new IntSetting.Builder()
        .name("delay-after-placing-container")
        .description("Time the player should wait before placing a container in ticks")
        .defaultValue(5)
        .sliderRange(1, 20)
        .build());

    public final Setting<Integer> delayBeforeOpeningContainerSetting = sgDelays.add(new IntSetting.Builder()
        .name("delay-before-opening-container")
        .description("Time the player should wait before opening a container in ticks")
        .defaultValue(5)
        .sliderRange(1, 20)
        .build());

    public final Setting<Integer> delayAfterOpeningContainerSetting = sgDelays.add(new IntSetting.Builder()
        .name("delay-after-opening-container")
        .description("Time the player should wait after opening a container in ticks")
        .defaultValue(5)
        .sliderRange(1, 20)
        .build());

    public final Setting<Integer> delayAfterSwappingItemSetting = sgDelays.add(new IntSetting.Builder()
        .name("delay-after-swapping-item")
        .description("Time the player should wait before it attempts to swap items")
        .defaultValue(5)
        .sliderRange(1, 20)
        .build());

    public final Setting<Integer> delayAfterRestockingSetting = sgDelays.add(new IntSetting.Builder()
        .name("delay-after-restocking")
        .description("Time the player should wait completing the restocking process")
        .defaultValue(10)
        .sliderRange(1, 20)
        .build());

    public InvManager() {
        super(Categories.Player, "inv-manager",
            "Manager module for inventory related stuff");
        INV = this;
    }

    // --- Tool durability helpers (KekMine's stance provides the settings) ---------------------------------

    private static boolean preventToolBreaking() {
        return KekMine.kekStance != null && KekMine.kekStance.preventToolBreaking.get();
    }

    private static int minToolDurability() {
        return KekMine.kekStance != null ? KekMine.kekStance.minToolDurability.get() : 25;
    }

    public static boolean isItemNotBrokenTool(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.getMaxDamage() - stack.getDamage() > minToolDurability();
    }

    // --- Container helpers --------------------------------------------------------------------------------

    private static boolean isValidContainer(BlockPos pos) {
        Block block = mc.world.getBlockState(pos).getBlock();
        return block instanceof ChestBlock ||
            block instanceof ShulkerBoxBlock ||
            block instanceof BarrelBlock ||
            block instanceof net.minecraft.block.HopperBlock ||
            block instanceof net.minecraft.block.DispenserBlock ||
            block instanceof net.minecraft.block.DropperBlock;
    }

    public static boolean isContainerOpen() {
        if (mc.player == null) return false;

        ScreenHandler handler = mc.player.currentScreenHandler;

        // Check for various container types
        return handler instanceof GenericContainerScreenHandler ||
            handler instanceof ShulkerBoxScreenHandler;
    }

    public static boolean openContainer(BlockPos pos) {
        if (mc.player == null || mc.world == null) return false;

        if (!isValidContainer(pos)) {
            return false;
        }

        if (isContainerOpen()) {
            return true;
        }

        Vec3d hitVec = Vec3d.ofCenter(pos);
        lookAtBlock(pos);
        BlockHitResult hitResult = new BlockHitResult(hitVec, Direction.UP, pos, false);

        sendSequencedInteractionPacket(hitResult);
        return false;
    }

    public static void sendSequencedInteractionPacket(BlockHitResult bhr) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        mc.interactionManager.sendSequencedPacket(mc.world, (sequence) ->
            new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, bhr, sequence));
    }

    private static void lookAtBlock(BlockPos blockPos) {
        if (mc.player == null) return;
        Vec3d eyesPos = mc.player.getEyePos();
        Vec3d vec = Vec3d.ofCenter(blockPos);

        double diffX = vec.x - eyesPos.x;
        double diffY = vec.y - eyesPos.y;
        double diffZ = vec.z - eyesPos.z;

        double r = Math.sqrt(diffX * diffX + diffY * diffY + diffZ * diffZ);
        double yaw = -Math.atan2(diffX, diffZ) / Math.PI * 180;
        double pitch = -Math.asin(diffY / r) / Math.PI * 180;

        mc.player.setYaw((float) yaw);
        mc.player.setPitch((float) pitch);
    }

    // --- Slot helpers -------------------------------------------------------------------------------------

    public static void moveItemToHotbar(Item item) {
        int slot = 0;
        for (int i = 9; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == item) {
                slot = i;
                break;
            }
        }
        if (slot != 0) {
            InvUtils.move().from(slot).to(findEmptyHotbarSlot());
        }
    }

    public static int moveItemstackToHotbar(ItemStack stack) {
        int dest = findEmptyHotbarSlot();
        if (mc.player == null || stack == null) return dest;
        int slot = mc.player.getInventory().getSlotWithStack(stack);
        if (slot != -1) InvUtils.move().from(slot).to(dest);
        return dest;
    }

    public static void selectHotbarSlot(int slot) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;

        // Clamp the slot between 0 and 8 (valid hotbar range)
        slot = Math.max(0, Math.min(8, slot));

        PlayerInventory inventory = mc.player.getInventory();
        if (CompatUtils.getSelectedSlot(inventory) == slot) return; // already selected

        CompatUtils.setSelectedSlot(inventory, slot);
        mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
    }

    public static int findEmptyHotbarSlot() {
        if (mc.player == null) return 8;

        for (int i = 0; i <= 8; i++) {
            ItemStack current = mc.player.getInventory().getStack(i);
            if (current.isEmpty()) return i;
        }
        return random(1, 7);
    }

    public static int findEmptyInventorySlot() {
        if (mc.player == null) return 35;

        for (int i = 9; i < 36; i++) {
            ItemStack current = mc.player.getInventory().getStack(i);
            if (current.isEmpty()) return i;
        }
        return random(9, 35);
    }

    public static boolean silentSwap(int slot, Runnable action) {
        if (mc.player == null || action == null) return false;
        if (slot < 0 || slot > 35) return false;
        boolean swapped = swapToSelected(slot);
        try {
            action.run();
            return true;
        } finally {
            if (swapped) swapToSelected(slot);
        }
    }

    public static boolean swapToSelected(int slot) {
        int currentSlot = CompatUtils.getSelectedSlot(mc.player.getInventory());
        if (slot == currentSlot) return false;
        int screenSlot = convertToScreenSlot(slot);
        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId,
            screenSlot, currentSlot,
            SlotActionType.SWAP, mc.player
        );
        return true;
    }

    public static int convertToScreenSlot(int slot) {
        if (slot >= 0 && slot <= 8) return 36 + slot;
        return slot;
    }

    public static int getHotbarSlotWithItem(Item item) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == item) return i;
        }
        return -1;
    }

    public static int getSlotWithItem(Item item) {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = Objects.requireNonNull(mc.player).getInventory().getStack(i);
            if (stack.getItem() == item) return i;
        }
        return -1;
    }

    public static int getSlotWithElytra() {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = Objects.requireNonNull(mc.player).getInventory().getStack(i);
            if (stack.getItem() == Items.ELYTRA && stack.getMaxDamage() - stack.getDamage() > ELYTRA_DURABILITY_THRESHOLD) return i;
        }
        return -1;
    }

    /** True for a non-elytra item equippable in the chest slot (chestplate-like). */
    private static boolean isChestEquipment(ItemStack stack) {
        if (stack == null || stack.isEmpty() || stack.isOf(Items.ELYTRA)) return false;
        //? if >=1.21.9 {
        var equippable = stack.get(DataComponentTypes.EQUIPPABLE);
        return equippable != null && equippable.slot() == EquipmentSlot.CHEST;
        //?} else {
        /*return stack.getItem() instanceof net.minecraft.item.ArmorItem armor && armor.getSlotType() == EquipmentSlot.CHEST;
        *///?}
    }

    /** True for items that glide when worn in the chest slot. */
    private static boolean hasGlider(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        //? if >=1.21.9 {
        return stack.getComponents().contains(DataComponentTypes.GLIDER);
        //?} else {
        /*return stack.isOf(Items.ELYTRA);
        *///?}
    }

    public static int getSlotWithChestplate() {
        if (mc.player == null) return -1;
        PlayerInventory inventory = mc.player.getInventory();

        for (int i = 0; i < 36; i++) {
            ItemStack stack = inventory.getStack(i);
            if (isChestEquipment(stack)) {
                return i;
            }
        }
        return -1;
    }

    public static void dropItem(int slot, boolean entireStack) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;

        mc.interactionManager.clickSlot(
            mc.player.currentScreenHandler.syncId,
            convertToScreenSlot(slot),
            entireStack ? 1 : 0,
            SlotActionType.THROW,
            mc.player
        );
    }

    public static void chestSwap() {
        if (mc.player == null) return;
        ItemStack currentItem = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        if (hasGlider(currentItem)) {
            int chest = getSlotWithChestplate();
            if (chest != -1) InvUtils.move().from(chest).toArmor(2);
        } else if (isChestEquipment(currentItem)) {
            int elytra = getSlotWithElytra();
            if (elytra != -1) InvUtils.move().from(elytra).toArmor(2);
        } else {
            int elytra = getSlotWithElytra();
            if (elytra != -1) InvUtils.move().from(elytra).toArmor(2);
        }
    }

    // --- Item / shulker queries ---------------------------------------------------------------------------

    public static ItemStack checkInventoryForItem(Item item) {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);

            if (stack.getItem() == item) return stack;
        }
        return null;
    }

    public static int countItemsInShulker(ItemStack shulker, Item item) {
        ItemStack[] containerItems = new ItemStack[27];
        Utils.getItemsInContainerItem(shulker, containerItems);
        int count = 0;

        for (ItemStack stack : containerItems) {
            if (stack != null && !stack.isEmpty() && stack.getItem() == item) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public static int countItemsOfTypeInShulker(ItemStack shulker, ComponentType<?> component) {
        ItemStack[] containerItems = new ItemStack[27];
        Utils.getItemsInContainerItem(shulker, containerItems);
        int count = 0;

        for (ItemStack stack : containerItems) {
            if (stack != null && !stack.isEmpty() && stack.getComponents().contains(component)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public static int countNormalItems(Item item) {
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                if (stack.getItem() == item) {
                    count += stack.getCount();
                }
            }
        }
        return count;
    }

    public static int countItemsInInventory(Item item) {
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack itemStack = mc.player.getInventory().getStack(i);
            if (!itemStack.isEmpty()) {
                if (itemStack.getItem() instanceof BlockItem && ((BlockItem) itemStack.getItem()).getBlock() instanceof ShulkerBoxBlock) {
                    count += countItemsInShulker(itemStack, item);
                }
                if (itemStack.getItem() == item) {
                    count += itemStack.getCount();
                }
            }
        }
        return count;
    }

    public static ItemStack checkInventoryForItemInShulker(Item item) {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = Objects.requireNonNull(mc.player).getInventory().getStack(i);

            if (stack.getItem() instanceof BlockItem && ((BlockItem) stack.getItem()).getBlock() instanceof ShulkerBoxBlock) {
                if (checkShulkerForItem(stack, item)) {
                    return stack;
                }
            }
        }
        return null;
    }

    public static ItemStack findShulkerWithLeastItems(Item item) {
        int count = 0;
        int least = 1729;
        ItemStack stack = null;
        for (int i = 0; i < 36; i++) {
            ItemStack itemStack = Objects.requireNonNull(mc.player).getInventory().getStack(i);

            if (itemStack.getItem() instanceof BlockItem && ((BlockItem) itemStack.getItem()).getBlock() instanceof ShulkerBoxBlock) {
                count = countItemsInShulker(itemStack, item);
                if (least > count && count > 0) {
                    least = count;
                    stack = itemStack;
                }
            }
        }
        return stack;
    }

    public static ItemStack findShulkerWithLeastItemsOfType(ComponentType<?> component) {
        int count = 0;
        int least = 99;
        ItemStack stack = null;
        for (int i = 0; i < 36; i++) {
            ItemStack itemStack = Objects.requireNonNull(mc.player).getInventory().getStack(i);

            if (itemStack.getItem() instanceof BlockItem && ((BlockItem) itemStack.getItem()).getBlock() instanceof ShulkerBoxBlock) {
                count = countItemsOfTypeInShulker(itemStack, component);
                if (least > count && count > 0) {
                    least = count;
                    stack = itemStack;
                }
            }
        }
        return stack;
    }

    public static ItemStack checkInventoryForItemTypeInShulker(ComponentType<?> component) {
        for (int i = 0; i < 36; i++) {
            ItemStack stack = Objects.requireNonNull(mc.player).getInventory().getStack(i);

            if (stack.getItem() instanceof BlockItem && ((BlockItem) stack.getItem()).getBlock() instanceof ShulkerBoxBlock) {
                if (checkShulkerForItemType(stack, component)) {
                    return stack;
                }
            }
        }
        return null;
    }

    public static boolean checkShulkerForItemType(ItemStack shulker, ComponentType<?> component) {
        ItemStack[] containerItems = new ItemStack[27];
        Utils.getItemsInContainerItem(shulker, containerItems);

        for (ItemStack stack : containerItems) {
            if (stack != null && !stack.isEmpty() && stack.getComponents().contains(component)) {
                if (component == DataComponentTypes.TOOL) {
                    if (stack.getMaxDamage() - stack.getDamage() > 50) {
                        return true;
                    }
                } else return true;
            }
        }
        return false;
    }

    public static boolean checkShulkerForItem(ItemStack shulker, Item targetItem) {
        ItemStack[] containerItems = new ItemStack[27];
        Utils.getItemsInContainerItem(shulker, containerItems);

        for (ItemStack stack : containerItems) {
            if (stack != null && !stack.isEmpty() && stack.getItem() == targetItem) {
                if (stack.isIn(ItemTags.PICKAXES)) {
                    if (stack.getMaxDamage() - stack.getDamage() > 50) return true;
                } else return true;
            }
        }
        return false;
    }

    public static boolean checkIfEmptyShulker(ItemStack shulker) {
        ComponentMap components = shulker.getComponents();

        if (components.contains(DataComponentTypes.CONTAINER)) {
            ItemStack[] containerItems = new ItemStack[27];
            Utils.getItemsInContainerItem(shulker, containerItems);

            for (ItemStack stack : containerItems) {
                if (stack != null && !stack.isEmpty()) {
                    return false; // If any stack is not empty, return false
                }
            }
            return true; // If all stacks are empty, return true
        }
        return false; // If no container component is present, it's not a valid shulker box
    }

    // --- Tool / hotbar switching --------------------------------------------------------------------------

    public static void switchToItem(Item item) {
        switchToItem(item, false);
    }

    /**
     * Selects {@code item} in the hotbar. When {@code silent} is true the previous slot is
     * remembered so a following {@link InvUtils#swapBack()} restores it inside the same tick.
     */
    public static void switchToItem(Item item, boolean silent) {
        assert mc.player != null;
        FindItemResult result = InvUtils.findInHotbar(itemStack -> itemStack.getItem() == item);
        if (result.found()) {
            InvUtils.swap(result.slot(), silent);
        } else {
            moveItemToHotbar(item);
        }
    }

    /**
     * Gets {@code item} into the main hand ready for a placement this tick. Silent placement
     * is taken from KekMine's silent-swap stance when KekMine is active; the original global
     * MusheorSystem silent-place toggle has no counterpart in this addon.
     */
    public static boolean prepareForPlacement(Item item) {
        assert mc.player != null;
        if (mc.player.getMainHandStack().getItem() == item) return true;

        boolean silent = KekMine.kekStance != null && KekMine.kekStance.isActive() && KekMine.kekStance.canSilentSwap();
        switchToItem(item, silent);

        return silent && mc.player.getMainHandStack().getItem() == item;
    }

    public static void switchToPickaxe(boolean silkTouch) {
        assert mc.player != null;
        double bestScore = -1;
        int bestSlot = -1;

        for (int i = 0; i < 9; i++) {
            ItemStack itemStack = mc.player.getInventory().getStack(i);
            if (hasEnchantments(itemStack, Enchantments.SILK_TOUCH) && silkTouch) continue;
            double score = itemStack.getMiningSpeedMultiplier(Blocks.ENDER_CHEST.getDefaultState());
            if (score > bestScore) { bestScore = score; bestSlot = i; }
        }
        if (bestSlot != -1) InvUtils.swap(bestSlot, false);
    }

    public static ItemStack getBestToolStack(BlockState state) {
        if (mc.player == null) return ItemStack.EMPTY;
        ItemStack bestStack = mc.player.getMainHandStack();
        float bestSpeed = 1.0f;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (preventToolBreaking() && !isItemNotBrokenTool(stack)) continue;
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestStack = stack;
            }
        }
        return bestStack;
    }

    public static void switchToBestTool(BlockPos blockPos) {
        assert mc.world != null && mc.player != null && blockPos != null;

        BlockState state = mc.world.getBlockState(blockPos);
        float bestSpeed = 1.0f;
        int bestSlot = -1;

        // Check hotbar for best tool and swap
        for (int i = 0; i < 9; i++) {
            ItemStack itemStack = mc.player.getInventory().getStack(i);
            if (!itemStack.isEmpty()) {
                if (preventToolBreaking() && !isItemNotBrokenTool(itemStack)) continue;
                float speed = itemStack.getMiningSpeedMultiplier(state);
                if (speed > bestSpeed && itemStack.isSuitableFor(state)) {
                    bestSpeed = speed;
                    bestSlot = i;
                }
            }
        }
        // if tool is in the hotbar, swap to it
        if (bestSlot != -1) {
            CompatUtils.setSelectedSlot(mc.player.getInventory(), bestSlot);
        } else {
            // if the tool in our main hand is broken, move it to inventory so we cannot use this
            if (isToolItem(mc.player.getMainHandStack())
                && !isItemNotBrokenTool(mc.player.getMainHandStack())) {
                InvUtils.move().from(CompatUtils.getSelectedSlot(mc.player.getInventory())).to(findEmptyInventorySlot());
            } else {
                // check the main inventory (slots 9..35 only - never armor/offhand) for a new non-broken tool
                for (int i = 9; i < 36; i++) {
                    ItemStack itemStack = mc.player.getInventory().getStack(i);
                    if (!itemStack.isEmpty()) {
                        if (preventToolBreaking() && !isItemNotBrokenTool(itemStack)) continue;
                        float speed = itemStack.getMiningSpeedMultiplier(state);
                        if (speed > bestSpeed && itemStack.isSuitableFor(state)) {
                            bestSpeed = speed;
                            bestSlot = i;
                        }
                    }
                }
                if (bestSlot != -1) {
                    // move the tool into the hotbar and select ITS hotbar destination - not the inventory
                    // index, which would push selectedSlot out of the valid 0-8 range and crash later reads.
                    int hotbarSlot = moveItemstackToHotbar(mc.player.getInventory().getStack(bestSlot));
                    CompatUtils.setSelectedSlot(mc.player.getInventory(), Math.max(0, Math.min(8, hotbarSlot)));
                }
            }
        }
    }

    private static boolean isToolItem(ItemStack stack) {
        return !stack.isEmpty() && stack.getComponents().contains(DataComponentTypes.TOOL);
    }

    public static int countUsablePickaxes(boolean allowSilkTouch) {
        assert mc.player != null;
        int count = 0;

        for (int i = 0; i < 36; i++) {
            ItemStack itemStack = mc.player.getInventory().getStack(i);
            if (itemStack.isIn(ItemTags.PICKAXES)) {
                if (preventToolBreaking()) {
                    if (!allowSilkTouch && !hasEnchantments(itemStack, Enchantments.SILK_TOUCH) && itemStack.getMaxDamage() - itemStack.getDamage() > minToolDurability())
                        count++;
                    if (allowSilkTouch && itemStack.getMaxDamage() - itemStack.getDamage() > minToolDurability()) count++;
                } else {
                    if (!allowSilkTouch && !hasEnchantments(itemStack, Enchantments.SILK_TOUCH))
                        count++;
                    else if (allowSilkTouch) count++;
                }
            }
        }
        return count;
    }

    public static int countBrokenPickaxes() {
        assert mc.player != null;
        int count = 0;

        for (int i = 0; i < 36; i++) {
            ItemStack itemStack = mc.player.getInventory().getStack(i);
            if (itemStack.isIn(ItemTags.PICKAXES) && itemStack.getMaxDamage() - itemStack.getDamage() <= minToolDurability()) {
                count++;
            }
        }
        return count;
    }

    public static int getBrokenPickaxeSlot() {
        assert mc.player != null;
        for (int i = 0; i < mc.player.currentScreenHandler.slots.size(); i++) {
            ItemStack itemStack = mc.player.currentScreenHandler.getSlot(i).getStack();
            if (itemStack.isIn(ItemTags.PICKAXES)) {
                if (itemStack.getMaxDamage() - itemStack.getDamage() <= minToolDurability() && i > 26) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static int countEmptySlots() {
        int emptyCount = 0;
        assert mc.player != null;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) emptyCount++;
        }
        return emptyCount;
    }

    public static int countEmptyContainerSlots(ScreenHandler handler) {
        int emptyCount = 0;
        int playerInvOffset = SlotUtils.indexToId(SlotUtils.MAIN_START);
        for (int i = 0; i < playerInvOffset; i++) {
            if (handler.getSlot(i).getStack().isEmpty()) emptyCount++;
        }
        return emptyCount;
    }

    public static boolean moveShulkerToHotbar(Item itemInShulker, int hotbarSlot) {
        ItemStack stack = findShulkerWithLeastItems(itemInShulker);

        if (stack == null) {
            return false;
        }

        int slot = mc.player.getInventory().getSlotWithStack(stack);
        if (slot == hotbarSlot) return true;  // already where we want it
        if (slot == -1) return false;         // vanished between the lookup and the move

        InvUtils.move().from(slot).to(hotbarSlot);

        return isShulker(mc.player.getInventory().getStack(hotbarSlot));
    }

    public static boolean moveShulkerWithItemTypeToHotbar(ComponentType<?> type, int hotbarSlot) {
        ItemStack stack = findShulkerWithLeastItemsOfType(type);

        if (stack == null) {
            return false;
        }

        int slot = mc.player.getInventory().getSlotWithStack(stack);
        if (slot == hotbarSlot) return true;
        if (slot == -1) return false;

        InvUtils.move().from(slot).to(hotbarSlot);

        // Confirm rather than assume. Both of these used to end in an unconditional `return true`, so a
        // click the screen handler refused still told the caller a shulker was waiting in the hotbar -
        // which is what latched swappedContainer and wedged the restock.
        return isShulker(mc.player.getInventory().getStack(hotbarSlot));
    }

    public static Item findShulkerItemPos(double radius) {
        if (mc.world == null || mc.player == null) return null;

        Box area = mc.player.getBoundingBox().expand(radius);

        for (ItemEntity itemEntity : mc.world.getEntitiesByClass(ItemEntity.class, area, e -> true)) {
            ItemStack stack = itemEntity.getStack();

            if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
                return itemEntity.getStack().getItem();
            }
        }
        return null;
    }

    /** True if {@code stack} is a shulker box item. */
    private static boolean isShulker(ItemStack stack) {
        return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock;
    }

    /**
     * Equips the pickaxe that mines an enderchest fastest, ignoring the {@code preventToolBreaking}
     * durability guard and pulling it out of the main inventory into the hotbar if needed.
     */
    public static boolean switchToFastestPickaxe() {
        if (mc.player == null) return false;
        BlockState echest = Blocks.ENDER_CHEST.getDefaultState();

        int bestSlot = -1;
        float bestSpeed = -1f;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isIn(ItemTags.PICKAXES)) continue;
            float speed = stack.getMiningSpeedMultiplier(echest);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }
        if (bestSlot == -1) return false;

        if (bestSlot < 9) {
            InvUtils.swap(bestSlot, false);
        } else {
            int hotbarSlot = moveItemstackToHotbar(mc.player.getInventory().getStack(bestSlot));
            selectHotbarSlot(hotbarSlot);
        }
        return true;
    }
}
