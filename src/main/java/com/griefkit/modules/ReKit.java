package com.griefkit.modules;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import meteordevelopment.meteorclient.systems.modules.Categories;
import com.griefkit.mixin.ClientWorldAccessor;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WVerticalList;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.KeybindSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.Keybind;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.entity.EquipmentSlot;

public class ReKit extends Module {
    private final SettingGroup sgGeneral = this.settings.getDefaultGroup();

    public final Setting<RekitMode> mode = sgGeneral.add(new EnumSetting.Builder<RekitMode>()
        .name("mode")
        .description("Auto = triggers on container open. OnKey = triggers on keybind.")
        .defaultValue(RekitMode.AUTO)
        .build());

    public final Setting<Keybind> key = sgGeneral.add(new KeybindSetting.Builder()
        .name("key")
        .description("Keybind to trigger standard rekit.")
        .defaultValue(Keybind.none())
        .visible(() -> mode.get() == RekitMode.ON_KEY)
        .build());

    public final Setting<String> loadout = sgGeneral.add(new StringSetting.Builder()
        .name("kit-name")
        .description("Name of the active kit. Leave blank to disable.")
        .defaultValue("")
        .build());

    public final Setting<Boolean> autoReKit = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-rekit")
        .description("Enables automatic shulker placement and rekit via hotkey.")
        .defaultValue(false)
        .build());

    public final Setting<Keybind> autoReKitKey = sgGeneral.add(new KeybindSetting.Builder()
        .name("auto-rekit-key")
        .description("Hotkey to place shulker silently, open, rekit, and close.")
        .defaultValue(Keybind.none())
        .visible(autoReKit::get)
        .build());

    public final Setting<Boolean> inventorySwap = sgGeneral.add(new BoolSetting.Builder()
        .name("inventory-swap")
        .description("Swaps a shulker box from inventory to hotbar if none is in hotbar.")
        .defaultValue(true)
        .visible(autoReKit::get)
        .build());

    public final Setting<Boolean> autoDump = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-dump")
        .description("Automatically opens nearby shulker boxes, applies kit, and closes.")
        .defaultValue(false)
        .build());

    public final Setting<Double> range = sgGeneral.add(new DoubleSetting.Builder()
        .name("range")
        .description("Max range to find a place or existing shulker.")
        .defaultValue(4.5)
        .min(1.0)
        .sliderMax(6.0)
        .build());

    public final Setting<Boolean> skipHotbar = sgGeneral.add(new BoolSetting.Builder()
        .name("skip-hotbar")
        .description("Keeps hotbar items untouched during rekit.")
        .defaultValue(false)
        .build());

    private final HashMap<String, HashMap<Integer, Item>> kitCache = new HashMap<>();
    private boolean keyWasPressed = false;
    private boolean autoKeyWasPressed = false;
    private int openDelayTicks = -1;
    private ScreenHandler pendingHandler = null;

    private enum ReKitState { IDLE, PLACING, WAITING_OPEN, APPLYING, CLOSING }
    private enum DumpState { IDLE, OPENING, APPLYING, CLOSING }

    private ReKitState reKitState = ReKitState.IDLE;
    private DumpState dumpState = DumpState.IDLE;

    private BlockPos placedShulkerPos = null;
    private BlockPos targetDumpPos = null;
    private int openRetryTimer = 0;
    private int applyWaitTicks = 0;
    private int waitingOpenTicks = 0;
    private final Set<BlockPos> processedShulkers = new HashSet<>();

    public ReKit() {
        super(Categories.Combat, "rekit", "Sorts inventory and supports auto-placing and auto-dumping shulkers.");
    }

    @Override
    public WWidget getWidget(GuiTheme theme) {
        WVerticalList list = theme.verticalList();
        WButton saveBtn = list.add(theme.button("Save current loadout")).widget();
        WButton clearBtn = list.add(theme.button("Clear kit cache")).widget();
        saveBtn.action = () -> this.saveKit(this.loadout.get());
        clearBtn.action = this::clearCache;
        return list;
    }

    @Override
    public void onActivate() {
        resetState();
        String name = this.loadout.get();
        if (name.isEmpty()) {
            this.info("No kit selected.");
            return;
        }
        HashMap<Integer, Item> kit = this.loadKit(name);
        if (kit == null) {
            this.info("Kit '§b%s§r' not found.", name);
        } else {
            this.kitCache.put(name, kit);
            this.info("Loaded kit '§b%s§r' (§b%d§r slots).", name, kit.size());
        }
    }

    @Override
    public void onDeactivate() {
        resetState();
    }

    private void resetState() {
        reKitState = ReKitState.IDLE;
        dumpState = DumpState.IDLE;
        placedShulkerPos = null;
        targetDumpPos = null;
        openRetryTimer = 0;
        applyWaitTicks = 0;
        waitingOpenTicks = 0;
        processedShulkers.clear();
    }

    @EventHandler
    private void onOpenScreen(OpenScreenEvent event) {
        if (reKitState == ReKitState.WAITING_OPEN) {
            reKitState = ReKitState.APPLYING;
            applyWaitTicks = 0;
            return;
        }
        if (dumpState == DumpState.OPENING) {
            dumpState = DumpState.APPLYING;
            applyWaitTicks = 0;
            return;
        }

        if (this.mode.get() != RekitMode.AUTO || mc.player == null) return;
        if (reKitState != ReKitState.IDLE || dumpState != DumpState.IDLE) return;

        if (event.screen instanceof HandledScreen && !(event.screen instanceof InventoryScreen)) {
            ScreenHandler handler = mc.player.currentScreenHandler;
            if (handler != null && handler != mc.player.playerScreenHandler) {
                this.pendingHandler = handler;
                this.openDelayTicks = 1;
            }
        }
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (event.packet instanceof PlayerInteractBlockC2SPacket packet) {
            if (mc.player == null) return;

            ItemStack mainStack = mc.player.getMainHandStack();
            ItemStack offStack = mc.player.getOffHandStack();

            boolean holdingShulker = (mainStack.getItem() instanceof BlockItem bi1 && bi1.getBlock() instanceof ShulkerBoxBlock) ||
                (offStack.getItem() instanceof BlockItem bi2 && bi2.getBlock() instanceof ShulkerBoxBlock);

            if (holdingShulker) {
                BlockHitResult hit = packet.getBlockHitResult();
                BlockPos placedPos = hit.getBlockPos().offset(hit.getSide()).toImmutable();
                processedShulkers.add(placedPos);
            }
        }
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        if (autoReKit.get()) {
            boolean autoPressed = this.autoReKitKey.get().isPressed();
            if (autoPressed && !this.autoKeyWasPressed) {
                this.autoKeyWasPressed = true;
                if (reKitState == ReKitState.IDLE) {
                    reKitState = ReKitState.PLACING;
                }
            } else if (!autoPressed) {
                this.autoKeyWasPressed = false;
            }

            if (reKitState == ReKitState.PLACING) {
                int shulkerSlot = findHotbarShulker();
                int swappedInvSlot = -1;

                if (shulkerSlot == -1 && inventorySwap.get() && mc.interactionManager != null) {
                    int invSlot = findInventoryShulker();
                    if (invSlot != -1) {
                        int hotbarSlot = com.griefkit.utils.CompatUtils.getSelectedSlot(mc.player.getInventory());
                        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, invSlot, hotbarSlot, SlotActionType.SWAP, mc.player);
                        shulkerSlot = hotbarSlot;
                        swappedInvSlot = invSlot;
                    }
                }

                if (shulkerSlot == -1) {
                    this.info("No shulker box found for AutoReKit.");
                    reKitState = ReKitState.IDLE;
                    return;
                }

                BlockPos targetPos = findBestPlacePos();
                if (targetPos != null) {
                    placedShulkerPos = targetPos;
                    processedShulkers.add(targetPos.toImmutable());
                    placeShulkerAirPlace(targetPos, shulkerSlot);

                    if (swappedInvSlot != -1 && mc.interactionManager != null) {
                        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, swappedInvSlot, shulkerSlot, SlotActionType.SWAP, mc.player);
                    }

                    BlockHitResult hitResult = new BlockHitResult(Vec3d.ofCenter(placedShulkerPos), Direction.UP, placedShulkerPos, false);
                    mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);

                    reKitState = ReKitState.WAITING_OPEN;
                    waitingOpenTicks = 0;
                } else {
                    if (swappedInvSlot != -1 && mc.interactionManager != null) {
                        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, swappedInvSlot, shulkerSlot, SlotActionType.SWAP, mc.player);
                    }
                    this.info("No valid space to place and open shulker. Skipping.");
                    reKitState = ReKitState.IDLE;
                }
                return;
            } else if (reKitState == ReKitState.WAITING_OPEN) {
                if (++waitingOpenTicks > 40) {
                    reKitState = ReKitState.IDLE;
                }
                return;
            } else if (reKitState == ReKitState.APPLYING) {
                ScreenHandler current = mc.player.currentScreenHandler;
                if (current != null && current != mc.player.playerScreenHandler) {
                    if (!hasContainerItems(current) && applyWaitTicks < 5) {
                        applyWaitTicks++;
                        return;
                    }
                    this.applyKit(current);
                    reKitState = ReKitState.CLOSING;
                }
                return;
            } else if (reKitState == ReKitState.CLOSING) {
                mc.player.closeHandledScreen();
                reKitState = ReKitState.IDLE;
                return;
            }
        }

        if (autoDump.get() && reKitState == ReKitState.IDLE) {
            if (dumpState == DumpState.IDLE) {
                BlockPos dumpPos = findExistingShulkerInRange();
                if (dumpPos != null) {
                    targetDumpPos = dumpPos;
                    dumpState = DumpState.OPENING;
                    openRetryTimer = 0;
                    return;
                }
            } else if (dumpState == DumpState.OPENING) {
                if (targetDumpPos == null || !(mc.world.getBlockState(targetDumpPos).getBlock() instanceof ShulkerBoxBlock)) {
                    dumpState = DumpState.IDLE;
                    return;
                }

                if (openRetryTimer <= 0) {
                    BlockHitResult hitResult = getBestHitResult(targetDumpPos);
                    int seq = ((ClientWorldAccessor) mc.world).griefkit$getPendingUpdateManager()
                        .incrementSequence().getSequence();

                    mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hitResult, seq));
                    mc.player.swingHand(Hand.MAIN_HAND);

                    openRetryTimer = 5;
                } else {
                    openRetryTimer--;
                }
                return;
            } else if (dumpState == DumpState.APPLYING) {
                ScreenHandler current = mc.player.currentScreenHandler;
                if (current != null && current != mc.player.playerScreenHandler) {
                    if (!hasContainerItems(current) && applyWaitTicks < 5) {
                        applyWaitTicks++;
                        return;
                    }
                    this.applyKit(current);
                    dumpState = DumpState.CLOSING;
                }
                return;
            } else if (dumpState == DumpState.CLOSING) {
                mc.player.closeHandledScreen();
                if (targetDumpPos != null) {
                    processedShulkers.add(targetDumpPos.toImmutable());
                }
                dumpState = DumpState.IDLE;
                targetDumpPos = null;
                return;
            }
        }

        if (this.openDelayTicks > 0 && --this.openDelayTicks == 0) {
            ScreenHandler current = mc.player.currentScreenHandler;
            if (current != null && current == this.pendingHandler) {
                this.applyKit(this.pendingHandler);
            }
            this.pendingHandler = null;
        }

        if (this.mode.get() == RekitMode.ON_KEY && !autoReKit.get()) {
            boolean pressed = this.key.get().isPressed();
            if (pressed && !this.keyWasPressed) {
                this.keyWasPressed = true;
                ScreenHandler handler = null;
                if (mc.currentScreen instanceof HandledScreen) {
                    ScreenHandler current = mc.player.currentScreenHandler;
                    if (current != null && current != mc.player.playerScreenHandler) handler = current;
                }
                this.applyKit(handler);
            } else if (!pressed) {
                this.keyWasPressed = false;
            }
        }
    }

    private int findHotbarShulker() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock) {
                return i;
            }
        }
        return -1;
    }

    private int findInventoryShulker() {
        for (int i = 9; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock) {
                return i;
            }
        }
        return -1;
    }

    private BlockHitResult getBestHitResult(BlockPos pos) {
        Vec3d eyes = mc.player.getEyePos();
        for (Direction dir : Direction.values()) {
            Vec3d hitVec = new Vec3d(
                pos.getX() + 0.5 + dir.getOffsetX() * 0.5,
                pos.getY() + 0.5 + dir.getOffsetY() * 0.5,
                pos.getZ() + 0.5 + dir.getOffsetZ() * 0.5
            );
            if (eyes.squaredDistanceTo(hitVec) <= 36.0) {
                return new BlockHitResult(hitVec, dir.getOpposite(), pos, false);
            }
        }
        return new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false);
    }

    private BlockPos findExistingShulkerInRange() {
        if (mc.player == null || mc.world == null) return null;
        BlockPos playerPos = mc.player.getBlockPos();
        int r = (int) Math.ceil(range.get());

        BlockPos closest = null;
        double minDist = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.iterate(playerPos.add(-r, -r, -r), playerPos.add(r, r, r))) {
            if (processedShulkers.contains(pos)) continue;

            BlockState state = mc.world.getBlockState(pos);
            if (state.getBlock() instanceof ShulkerBoxBlock) {
                double dist = playerPos.getSquaredDistance(pos);
                if (dist <= r * r) {
                    if (dist < minDist) {
                        minDist = dist;
                        closest = pos.toImmutable();
                    }
                }
            }
        }
        return closest;
    }

    private BlockPos findBestPlacePos() {
        if (mc.player == null || mc.world == null) return null;
        double maxRange = range.get();

        BlockPos bestFrontPos = null;
        double bestFrontScore = -Double.MAX_VALUE;

        BlockPos bestFallbackPos = null;
        double minFallbackSqDist = Double.MAX_VALUE;

        Box expandedBb = mc.player.getBoundingBox().expand(0.05, 0.0, 0.05);
        Set<BlockPos> excludedPositions = new HashSet<>();

        for (int x = (int) Math.floor(expandedBb.minX); x <= (int) Math.floor(expandedBb.maxX); x++) {
            for (int y = (int) Math.floor(expandedBb.minY); y <= (int) Math.floor(expandedBb.maxY); y++) {
                for (int z = (int) Math.floor(expandedBb.minZ); z <= (int) Math.floor(expandedBb.maxZ); z++) {
                    excludedPositions.add(new BlockPos(x, y, z));
                    excludedPositions.add(new BlockPos(x, y - 1, z));
                    excludedPositions.add(new BlockPos(x, y + 1, z));
                }
            }
        }

        Vec3d eyePos = mc.player.getEyePos();
        Vec3d lookVec = mc.player.getRotationVec(1.0f).normalize();
        BlockPos playerBlockPos = mc.player.getBlockPos();
        int r = (int) Math.ceil(maxRange);

        for (int x = -r; x <= r; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = playerBlockPos.add(x, y, z);

                    if (excludedPositions.contains(pos)) {
                        continue;
                    }

                    Box blockBox = new Box(pos);
                    if (mc.player.getBoundingBox().intersects(blockBox)) {
                        continue;
                    }

                    double hDist = Math.hypot((pos.getX() + 0.5) - mc.player.getX(), (pos.getZ() + 0.5) - mc.player.getZ());
                    if (hDist < 1.2) {
                        continue;
                    }

                    Vec3d center = Vec3d.ofCenter(pos);
                    double sqDist = mc.player.squaredDistanceTo(center);
                    if (sqDist > maxRange * maxRange) continue;

                    if (mc.world.getBlockState(pos).isReplaceable() && mc.world.getBlockState(pos.up()).isReplaceable()) {
                        Vec3d toPos = center.subtract(eyePos);
                        double len = toPos.length();
                        double dot = len > 1e-4 ? lookVec.dotProduct(toPos.multiply(1.0 / len)) : 0.0;

                        if (dot > 0.35) {
                            double score = dot * 3.0 - Math.sqrt(sqDist) * 0.25;
                            if (score > bestFrontScore) {
                                bestFrontScore = score;
                                bestFrontPos = pos.toImmutable();
                            }
                        } else {
                            if (sqDist < minFallbackSqDist) {
                                minFallbackSqDist = sqDist;
                                bestFallbackPos = pos.toImmutable();
                            }
                        }
                    }
                }
            }
        }
        return bestFrontPos != null ? bestFrontPos : bestFallbackPos;
    }

    private void placeShulkerAirPlace(BlockPos pos, int slot) {
        try {
            InvUtils.swap(slot, true);
            ItemStack heldStack = mc.player.getInventory().getStack(slot);
            if (!(heldStack.getItem() instanceof BlockItem)) {
                InvUtils.swapBack();
                return;
            }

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
                mc.world.setBlockState(pos, bi.getBlock().getDefaultState(), 3);
            }

            InvUtils.swapBack();
        } catch (Exception ignored) {}
    }

    private boolean hasContainerItems(ScreenHandler handler) {
        int containerSize = handler.slots.size() - 36;
        for (int i = 0; i < containerSize; i++) {
            if (!handler.getSlot(i).getStack().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public void applyKit(ScreenHandler containerHandler) {
        if (mc.player == null) return;
        String name = this.loadout.get();
        if (name.isEmpty()) return;

        HashMap<Integer, Item> kit = this.kitCache.computeIfAbsent(name, this::loadKit);
        if (kit == null) {
            this.info("Kit '§b%s§r' not found.", name);
            return;
        }

        Set<Integer> kitSlots = kit.keySet();
        int syncId = this.getSyncId(containerHandler);
        boolean hasContainer = containerHandler != null && containerHandler != mc.player.playerScreenHandler;
        int containerSize = hasContainer ? containerHandler.slots.size() - 36 : 0;

        Item[] invItem = new Item[36];
        int[] invCount = new int[36];
        for (int i = 0; i < 36; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            invItem[i] = s.getItem();
            invCount[i] = s.getCount();
        }

        Item[] conItem = new Item[containerSize];
        int[] conCount = new int[containerSize];
        for (int i = 0; i < containerSize; i++) {
            ItemStack s = containerHandler.getSlot(i).getStack();
            conItem[i] = s.getItem();
            conCount[i] = s.getCount();
        }

        ItemStack chestEquipped = mc.player.getEquippedStack(EquipmentSlot.CHEST);
        boolean wearingChestplate = !chestEquipped.isEmpty() && com.griefkit.utils.CompatUtils.getItemId(chestEquipped.getItem()).contains("chestplate");

        List<MoveOp> plan = new ArrayList<>();
        for (Map.Entry<Integer, Item> entry : kit.entrySet()) {
            int targetInv = entry.getKey();

            if (skipHotbar.get() && targetInv >= 0 && targetInv <= 8) {
                continue;
            }

            Item targetItem = entry.getValue();
            String itemId = com.griefkit.utils.CompatUtils.getItemId(targetItem);
            boolean isEnchantedGoldenApple = itemId.contains("enchanted_golden_apple");
            boolean isElytra = itemId.contains("elytra");

            if (isElytra) {
                if (wearingChestplate) {
                    continue;
                }
                Item currentItemInSlot = invItem[targetInv];
                String currentItemId = com.griefkit.utils.CompatUtils.getItemId(currentItemInSlot);
                if (currentItemId.contains("chestplate")) {
                    continue;
                }
            }

            int maxCount = targetItem.getMaxCount();
            int targetScreen = this.toScreenSlot(targetInv, containerHandler);
            int current = invItem[targetInv] == targetItem ? invCount[targetInv] : 0;
            if (current >= maxCount) continue;

            boolean isStackable = maxCount > 1;

            // ターゲットのスロットに別のアイテムが入っている場合
            if (!(invCount[targetInv] <= 0 || invItem[targetInv] == targetItem)) {
                Item misplacedItem = invItem[targetInv];
                int correctKitSlot = findKitSlotFor(kit, misplacedItem, targetInv);

                if (correctKitSlot != -1) {
                    // ★ そのアイテム本来の正しいキットスロットへ直接スワップ（入れ替え）させる
                    int correctScreen = this.toScreenSlot(correctKitSlot, containerHandler);
                    plan.add(new MoveOp(targetScreen, correctScreen, -1));

                    // シミュレーション上のインベントリ状態を更新
                    invItem[targetInv] = invItem[correctKitSlot];
                    invItem[correctKitSlot] = misplacedItem;
                } else {
                    int freeSlot = this.findFreeSlot(invCount, kitSlots, targetInv);
                    if (freeSlot != -1) {
                        plan.add(new MoveOp(targetScreen, this.toScreenSlot(freeSlot, containerHandler), -1));
                        invItem[freeSlot] = misplacedItem;
                        invCount[freeSlot] = invCount[targetInv];
                    } else if (!isEnchantedGoldenApple && containerSize > 0) {
                        plan.add(new MoveOp(targetScreen, -1, -1));
                    } else {
                        int forcedFreeSlot = this.findAnyFreeSlotIncludingKit(invCount, targetInv);
                        if (forcedFreeSlot != -1) {
                            plan.add(new MoveOp(targetScreen, this.toScreenSlot(forcedFreeSlot, containerHandler), -1));
                            invItem[forcedFreeSlot] = misplacedItem;
                            invCount[forcedFreeSlot] = invCount[targetInv];
                        } else if (containerSize > 0) {
                            plan.add(new MoveOp(targetScreen, -1, -1));
                        } else {
                            continue;
                        }
                    }
                }
                invItem[targetInv] = Items.AIR;
                invCount[targetInv] = 0;
                current = 0;
            }

            int remaining = maxCount - current;

            if (!isStackable) {
                for (int i = 0; i < 36 && remaining > 0; i++) {
                    if (skipHotbar.get() && i >= 0 && i <= 8) {
                        continue;
                    }

                    if (invItem[i] == targetItem && i != targetInv && invCount[i] != 0) {
                        Item kitAtI = kit.get(i);
                        if (kitAtI == null || kitAtI != targetItem) {
                            int fromScreen = this.toScreenSlot(i, containerHandler);
                            int moved = Math.min(invCount[i], remaining);
                            plan.add(new MoveOp(fromScreen, targetScreen, invCount[i] > remaining ? fromScreen : -1));
                            invCount[i] -= moved;
                            if (invCount[i] == 0) invItem[i] = Items.AIR;
                            invCount[targetInv] += moved;
                            invItem[targetInv] = targetItem;
                            remaining -= moved;
                        }
                    }
                }
            }

            for (int i = 0; i < containerSize && remaining > 0; i++) {
                if (conItem[i] == targetItem && conCount[i] != 0) {
                    int moved = Math.min(conCount[i], remaining);
                    plan.add(new MoveOp(i, targetScreen, conCount[i] > remaining ? i : -1));
                    conCount[i] -= moved;
                    if (conCount[i] == 0) conItem[i] = Items.AIR;
                    invCount[targetInv] += moved;
                    invItem[targetInv] = targetItem;
                    remaining -= moved;
                }
            }
        }

        for (MoveOp op : plan) {
            if (op.to() == -1) {
                mc.interactionManager.clickSlot(syncId, op.from(), 0, SlotActionType.QUICK_MOVE, mc.player);
            } else {
                mc.interactionManager.clickSlot(syncId, op.from(), 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(syncId, op.to(), 0, SlotActionType.PICKUP, mc.player);
                if (op.returnTo() != -1) {
                    mc.interactionManager.clickSlot(syncId, op.returnTo(), 0, SlotActionType.PICKUP, mc.player);
                }
            }
        }
    }

    // 間違った位置に入り込んでいるアイテムが、本来どのキットスロットに属しているかを逆引きする
    private int findKitSlotFor(HashMap<Integer, Item> kit, Item item, int excludeSlot) {
        for (Map.Entry<Integer, Item> entry : kit.entrySet()) {
            if (entry.getKey() != excludeSlot && entry.getValue() == item) {
                return entry.getKey();
            }
        }
        return -1;
    }

    private int toScreenSlot(int invSlot, ScreenHandler containerHandler) {
        if (containerHandler != null && containerHandler != mc.player.playerScreenHandler) {
            int containerSize = containerHandler.slots.size() - 36;
            return invSlot <= 8 ? containerSize + 27 + invSlot : containerSize + (invSlot - 9);
        }
        return invSlot <= 8 ? 36 + invSlot : invSlot;
    }

    private int getSyncId(ScreenHandler containerHandler) {
        return containerHandler != null && containerHandler != mc.player.playerScreenHandler
            ? containerHandler.syncId
            : mc.player.playerScreenHandler.syncId;
    }

    private int findFreeSlot(int[] invCount, Set<Integer> kitSlots, int exclude) {
        for (int i = 35; i >= 9; i--) {
            if (skipHotbar.get() && i >= 0 && i <= 8) continue;
            if (i != exclude && !kitSlots.contains(i) && invCount[i] == 0) return i;
        }
        if (!skipHotbar.get()) {
            for (int i = 8; i >= 0; i--) {
                if (i != exclude && !kitSlots.contains(i) && invCount[i] == 0) return i;
            }
        }
        return -1;
    }

    private int findAnyFreeSlotIncludingKit(int[] invCount, int exclude) {
        for (int i = 35; i >= 9; i--) {
            if (skipHotbar.get() && i >= 0 && i <= 8) continue;
            if (i != exclude && invCount[i] == 0) return i;
        }
        if (!skipHotbar.get()) {
            for (int i = 8; i >= 0; i--) {
                if (i != exclude && invCount[i] == 0) return i;
            }
        }
        return -1;
    }

    public void saveKit(String kitName) {
        if (kitName == null || kitName.isEmpty()) {
            this.info("Set a kit name first.");
            return;
        }
        if (mc.player == null) return;

        Map<String, String> kitData = new LinkedHashMap<>();
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                kitData.put(String.valueOf(i), com.griefkit.utils.CompatUtils.getItemId(stack.getItem()));
            }
        }

        File file = this.kitFile(kitName);
        if (file == null) return;
        file.getParentFile().mkdirs();
        try (Writer writer = new FileWriter(file)) {
            new Gson().toJson(kitData, writer);
        } catch (IOException e) {
            this.error("Failed to save kit: %s", e.getMessage());
            return;
        }
        HashMap<Integer, Item> itemMap = this.parseKit(kitData);
        this.kitCache.put(kitName, itemMap);
        this.info("Saved kit '§b%s§r' (§b%d§r slots).", kitName, itemMap.size());
    }

    public HashMap<Integer, Item> loadKit(String kitName) {
        File file = this.kitFile(kitName);
        if (file == null || !file.exists()) return null;
        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken<HashMap<String, String>>() {}.getType();
            HashMap<String, String> raw = new Gson().fromJson(reader, type);
            return raw == null ? null : this.parseKit(raw);
        } catch (Exception e) {
            this.error("Failed to load kit '§b%s§r': %s", kitName, e.getMessage());
            return null;
        }
    }

    private HashMap<Integer, Item> parseKit(Map<String, String> raw) {
        HashMap<Integer, Item> map = new HashMap<>();
        for (Map.Entry<String, String> e : raw.entrySet()) {
            try {
                int slot = Integer.parseInt(e.getKey());
                if (slot >= 0 && slot <= 35) {
                    Item item = com.griefkit.utils.CompatUtils.getItemByIdentifier(e.getValue());
                    if (item != Items.AIR) map.put(slot, item);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return map;
    }

    public File kitFile(String kitName) {
        if (kitName == null || kitName.isEmpty()) return null;
        try {
            return new File(new File(new File(MeteorClient.FOLDER, "musheor"), "kits"), kitName + ".json");
        } catch (NullPointerException e) {
            return null;
        }
    }

    public void clearCache() {
        this.kitCache.clear();
        this.info("Cleared kit cache.");
    }

    public void deleteKit(String name) {
        this.kitCache.remove(name);
        File file = this.kitFile(name);
        if (file != null && file.exists() && file.delete()) {
            this.info("Deleted kit '§b%s§r'.", name);
        }
    }

    public boolean hasKit(String name) {
        if (this.kitCache.containsKey(name)) return true;
        File file = this.kitFile(name);
        return file != null && file.exists();
    }

    public List<String> listKits() {
        File kitsDir = new File(new File(MeteorClient.FOLDER, "musheor"), "kits");
        if (!kitsDir.exists()) return Collections.emptyList();
        File[] files = kitsDir.listFiles((d, n) -> n.endsWith(".json"));
        if (files == null) return Collections.emptyList();
        List<String> names = new ArrayList<>();
        for (File f : files) names.add(f.getName().replace(".json", ""));
        return names;
    }

    private record MoveOp(int from, int to, int returnTo) { }

    public enum RekitMode { AUTO, ON_KEY }
}
