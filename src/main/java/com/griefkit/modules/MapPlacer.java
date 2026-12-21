package com.griefkit.modules;

import com.griefkit.utils.CompatUtils;
import com.griefkit.utils.entity.InventoryUtil;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.UUID;

public class MapPlacer extends Module {
    public enum Mode {
        PlaceFrame,
        FillEmptyFrames
    }

    private enum State {
        Idle,
        PlaceFrame,
        WaitForFrame
    }

    private final Setting<Mode> mode = settings.getDefaultGroup().add(new EnumSetting.Builder<Mode>()
        .name("mode")
        .description("Place an item frame on the clicked block face, or fill nearby empty frames.")
        .defaultValue(Mode.PlaceFrame)
        .build()
    );

    private final Setting<Double> radius = settings.getDefaultGroup().add(new DoubleSetting.Builder()
        .name("radius")
        .description("Maximum distance to search for empty frames.")
        .defaultValue(4)
        .range(1, 8)
        .sliderRange(1, 8)
        .visible(() -> mode.get() == Mode.FillEmptyFrames)
        .build()
    );

    private final Setting<Integer> delay = settings.getDefaultGroup().add(new IntSetting.Builder()
        .name("delay")
        .description("Minimum ticks between map placements.")
        .defaultValue(10)
        .range(1, 60)
        .sliderRange(1, 60)
        .visible(() -> mode.get() == Mode.FillEmptyFrames)
        .build()
    );

    private State state = State.Idle;
    private BlockHitResult pendingHit;
    private BlockPos pendingFramePos;
    private Direction pendingFacing;
    private Hand pendingMapHand;
    private int waitTicks;
    private int fillCooldown;
    private UUID lastFrameAttempt;

    public MapPlacer() {
        super(Categories.Misc, "MapPlacer", "Places item frames and maps, or fills nearby empty frames.");
    }

    @Override
    public void onDeactivate() {
        clearPending();
        fillCooldown = 0;
        lastFrameAttempt = null;
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (mode.get() != Mode.PlaceFrame || state != State.Idle || mc.player == null || mc.world == null) return;
        if (mc.currentScreen != null || !(event.packet instanceof net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket packet)) return;

        Hand hand = packet.getHand();
        if (!isMap(mc.player.getStackInHand(hand))) return;

        event.cancel();
        pendingHit = packet.getBlockHitResult();
        pendingFramePos = pendingHit.getBlockPos().offset(pendingHit.getSide()).toImmutable();
        pendingFacing = pendingHit.getSide();
        pendingMapHand = hand;
        state = State.PlaceFrame;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.getNetworkHandler() == null) {
            clearPending();
            return;
        }

        if (mc.currentScreen != null) {
            clearPending();
            return;
        }

        if (state == State.PlaceFrame) {
            placeFrame();
            return;
        }
        if (state == State.WaitForFrame) {
            finishFramePlacement();
            return;
        }
        if (mode.get() == Mode.FillEmptyFrames) fillNearestFrame();
    }

    private void placeFrame() {
        if (pendingHit == null || pendingMapHand == null || !isMap(mc.player.getStackInHand(pendingMapHand))) {
            clearPending();
            return;
        }

        if (mc.player.getOffHandStack().isOf(Items.ITEM_FRAME)) {
            ActionResult result = mc.interactionManager.interactBlock(mc.player, Hand.OFF_HAND, pendingHit);
            if (result.isAccepted()) state = State.WaitForFrame;
            else clearPending();
            return;
        }

        int frameSlot = findFrameSlot();
        if (frameSlot == -1) {
            info("No item frame found in inventory.");
            clearPending();
            return;
        }

        PlayerInventory inventory = mc.player.getInventory();
        int previousSlot = CompatUtils.getSelectedSlot(inventory);
        boolean inventorySwap = frameSlot < 36;
        int hotbarSlot = inventorySwap ? previousSlot : frameSlot - 36;
        if (inventorySwap) {
            mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, frameSlot, hotbarSlot, SlotActionType.SWAP, mc.player);
        } else {
            InventoryUtil.switchToSlot(hotbarSlot);
        }

        try {
            ActionResult result = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, pendingHit);
            if (result.isAccepted()) state = State.WaitForFrame;
            else clearPending();
        } finally {
            if (inventorySwap) {
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, frameSlot, hotbarSlot, SlotActionType.SWAP, mc.player);
            } else {
                InventoryUtil.switchToSlot(previousSlot);
            }
        }
    }

    private void finishFramePlacement() {
        if (++waitTicks > 10) {
            clearPending();
            return;
        }

        ItemFrameEntity frame = findFrame(pendingFramePos, pendingFacing);
        if (frame == null) return;
        if (!isMap(mc.player.getStackInHand(pendingMapHand))) {
            clearPending();
            return;
        }

        ActionResult result = mc.interactionManager.interactEntity(mc.player, frame, pendingMapHand);
        if (result.isAccepted()) clearPending();
    }

    private void fillNearestFrame() {
        if (fillCooldown > 0) {
            fillCooldown--;
            return;
        }

        Hand mapHand = getMapHand();
        if (mapHand == null || mc.player.isUsingItem()) return;

        Box searchBox = mc.player.getBoundingBox().expand(radius.get());
        ItemFrameEntity frame = mc.world.getEntitiesByClass(ItemFrameEntity.class, searchBox,
                candidate -> candidate.getHeldItemStack().isEmpty()
                    && !candidate.getUuid().equals(lastFrameAttempt)
                    && candidate.squaredDistanceTo(mc.player) <= radius.get() * radius.get())
            .stream()
            .min(Comparator.comparingDouble(candidate -> candidate.squaredDistanceTo(mc.player)))
            .orElse(null);
        if (frame == null) return;

        ActionResult result = mc.interactionManager.interactEntity(mc.player, frame, mapHand);
        if (result.isAccepted()) {
            lastFrameAttempt = frame.getUuid();
            fillCooldown = delay.get();
        }
    }

    private ItemFrameEntity findFrame(BlockPos pos, Direction facing) {
        Vec3d center = Vec3d.ofCenter(pos);
        Box box = new Box(pos).expand(0.25);
        return mc.world.getEntitiesByClass(ItemFrameEntity.class, box, frame ->
                frame.getBlockPos().equals(pos)
                    && frame.getHorizontalFacing() == facing
                    && frame.getHeldItemStack().isEmpty())
            .stream()
            .min(Comparator.comparingDouble(frame -> frame.squaredDistanceTo(center)))
            .orElse(null);
    }

    private Hand getMapHand() {
        if (isMap(mc.player.getMainHandStack())) return Hand.MAIN_HAND;
        if (isMap(mc.player.getOffHandStack())) return Hand.OFF_HAND;
        return null;
    }

    private int findFrameSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ITEM_FRAME)) return i + 36;
        }
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.ITEM_FRAME)) return i;
        }
        return -1;
    }

    private boolean isMap(ItemStack stack) {
        return stack.isOf(Items.FILLED_MAP) || stack.isOf(Items.MAP);
    }

    private void clearPending() {
        state = State.Idle;
        pendingHit = null;
        pendingFramePos = null;
        pendingFacing = null;
        pendingMapHand = null;
        waitTicks = 0;
    }
}
