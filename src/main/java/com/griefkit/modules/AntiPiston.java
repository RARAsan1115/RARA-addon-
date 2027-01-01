package com.griefkit.modules;

import meteordevelopment.meteorclient.systems.modules.Categories;
import com.griefkit.helpers.gooner.SwapSession;
import com.griefkit.mixin.ClientWorldAccessor;
import com.griefkit.utils.CompatUtils;
import com.griefkit.utils.entity.InventoryUtil;
import com.griefkit.utils.rotation.Rotation;
import com.griefkit.utils.world.BlockUtil;
import meteordevelopment.meteorclient.utils.entity.DamageUtils;
import meteordevelopment.meteorclient.utils.world.BlockUtils;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.*;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AntiPiston extends Module {
    public enum SwapMode {
        SilentOffhand,   // オフハンドサイレントスワップ（AirPlace方式）
        SilentMainhand,  // メインハンドスロット偽装（高速・同期ズレなし）
        Normal           // 通常スワップ（InvUtils）
    }

    private enum TrackedKind {
        PISTON,
        PISTON_HEAD,
        REDSTONE
    }

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    private final Setting<Double> range = sgGeneral.add(new DoubleSetting.Builder()
        .name("range")
        .description("監視・防御する最大距離")
        .defaultValue(4.5)
        .min(1.0)
        .sliderMax(6.0)
        .build()
    );

    private final Setting<Integer> blocksPerTick = sgGeneral.add(new IntSetting.Builder()
        .name("blocks-per-tick")
        .description("Maximum number of defensive blocks placed per tick")
        .defaultValue(4)
        .range(1, 8)
        .sliderRange(1, 8)
        .build()
    );

    private final Setting<SwapMode> swapMode = sgGeneral.add(new EnumSetting.Builder<SwapMode>()
        .name("swap-mode")
        .description("設置時のスワップ方式")
        .defaultValue(SwapMode.SilentOffhand)
        .build()
    );

    private final Setting<Boolean> placeOnPistonHead = sgGeneral.add(new BoolSetting.Builder()
        .name("place-on-piston-head")
        .description("ピストンヘッドがあった場所にブロックを置く")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> placeOnPiston = sgGeneral.add(new BoolSetting.Builder()
        .name("place-on-piston")
        .description("ピストンがあった場所にブロックを置く")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> placeOnRedstone = sgGeneral.add(new BoolSetting.Builder()
        .name("place-on-redstone")
        .description("レッドストーンブロックがあった場所にブロックを置く")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> breakCrystals = sgGeneral.add(new BoolSetting.Builder()
        .name("break-crystals")
        .description("ピストン周辺のエンドクリスタルを自動で破壊する (Coyduck AntiPiston)")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> popIfPushed = sgGeneral.add(new BoolSetting.Builder()
        .name("pop-if-pushed")
        .description("Allows breaking a dangerous crystal only when an imminent push and spare offhand totem can cover the damage")
        .defaultValue(false)
        .visible(breakCrystals::get)
        .build()
    );

    private final Setting<Boolean> mine = sgGeneral.add(new BoolSetting.Builder()
        .name("mine")
        .description("Mines threatening pistons or nearby redstone power sources")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> preBlock = sgGeneral.add(new BoolSetting.Builder()
        .name("pre-block")
        .description("自分の方を向いている敵ピストンの押し出し先を事前に塞ぐ (Coyduck AntiPiston)")
        .defaultValue(true)
        .build()
    );

    private final Setting<List<Block>> blocks = sgGeneral.add(new BlockListSetting.Builder()
        .name("blocks")
        .description("防御に使用するブロック（優先順）")
        .defaultValue(Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN, Blocks.ENDER_CHEST)
        .build()
    );

    private final Setting<Boolean> airPlace = sgGeneral.add(new BoolSetting.Builder()
        .name("air-place")
        .description("周囲に足場がない場合でも空中に直接設置する（AirPlaceパケット）")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> inventorySwap = sgGeneral.add(new BoolSetting.Builder()
        .name("inventory-swap")
        .description("ホットバーにブロックがない場合、インベントリ内から自動で一時スワップして設置")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> clientState = sgGeneral.add(new BoolSetting.Builder()
        .name("client-placement")
        .description("パケット送信直後にクライアント側のブロックを即座に更新して保護")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> swing = sgGeneral.add(new BoolSetting.Builder()
        .name("swing")
        .description("設置時に腕を振る")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> rotate = sgGeneral.add(new BoolSetting.Builder()
        .name("rotate")
        .description("Rotates toward defensive placements, crystals, and mined blocks")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> chatInfo = sgGeneral.add(new BoolSetting.Builder()
        .name("chat-info")
        .description("ブロックを設置して防御した際にチャット通知を表示する")
        .defaultValue(true)
        .build()
    );

    // --- 描画設定 ---
    private final Setting<Boolean> render = sgRender.add(new BoolSetting.Builder()
        .name("render")
        .description("ブロックした位置をハイライト表示する")
        .defaultValue(true)
        .build()
    );

    private final Setting<ShapeMode> shapeMode = sgRender.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("描画モード")
        .defaultValue(ShapeMode.Both)
        .visible(render::get)
        .build()
    );

    private final Setting<SettingColor> sideColor = sgRender.add(new ColorSetting.Builder()
        .name("side-color")
        .description("面の描画色")
        .defaultValue(new SettingColor(140, 20, 220, 60))
        .visible(render::get)
        .build()
    );

    private final Setting<SettingColor> lineColor = sgRender.add(new ColorSetting.Builder()
        .name("line-color")
        .description("枠線の描画色")
        .defaultValue(new SettingColor(220, 50, 255, 200))
        .visible(render::get)
        .build()
    );

    private final Setting<Integer> renderTime = sgRender.add(new IntSetting.Builder()
        .name("render-time")
        .description("ハイライトの表示時間（ミリ秒）")
        .defaultValue(1000)
        .min(100)
        .sliderMax(3000)
        .visible(render::get)
        .build()
    );

    // 自分が置いたピストンおよびレッドストーンブロックの保護キャッシュ（pos -> 有効期限タイムスタンプ）
    private final Map<BlockPos, Long> myPistons = new ConcurrentHashMap<>();
    private final Map<BlockPos, Long> myRedstoneBlocks = new ConcurrentHashMap<>();

    // 直近に存在していた脅威ブロック位置のキャッシュ（pos -> kind）
    private final Map<BlockPos, TrackedKind> trackedTargets = new ConcurrentHashMap<>();

    // 描画用の座標と期限
    private final Map<BlockPos, Long> renderBlocks = new ConcurrentHashMap<>();

    // 同一座標への多重クリスタル攻撃防止
    private final Map<Integer, Long> brokenCrystals = new ConcurrentHashMap<>();
    private int placementBudget;
    private boolean minedThisTick;

    public AntiPiston() {
        super(Categories.Combat, "anti-piston", "PistonCrystalBlocker + Coyduck AntiPiston統合版。自分のピストン/赤石ブロックを除外しつつ高速防御します。");
    }

    @Override
    public void onActivate() {
        myPistons.clear();
        myRedstoneBlocks.clear();
        trackedTargets.clear();
        renderBlocks.clear();
        brokenCrystals.clear();
        placementBudget = blocksPerTick.get();
    }

    @Override
    public void onDeactivate() {
        myPistons.clear();
        myRedstoneBlocks.clear();
        trackedTargets.clear();
        renderBlocks.clear();
        brokenCrystals.clear();
        placementBudget = 0;
    }

    private boolean isPistonItem(ItemStack stack) {
        return stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof PistonBlock;
    }

    private boolean isRedstoneItem(ItemStack stack) {
        return stack.getItem() instanceof BlockItem bi && isRedstoneBlock(bi.getBlock());
    }

    private boolean isRedstoneBlock(Block block) {
        return block == Blocks.REDSTONE_BLOCK
            || block == Blocks.REDSTONE_TORCH
            || block == Blocks.REDSTONE_WALL_TORCH
            || block instanceof RedstoneWireBlock
            || block instanceof AbstractRedstoneGateBlock;
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (mc.player == null || mc.world == null) return;

        // 自分が設置したピストン・レッドストーンブロックを自動保護
        if (event.packet instanceof PlayerInteractBlockC2SPacket packet) {
            ItemStack stack = mc.player.getStackInHand(packet.getHand());
            boolean isPiston = isPistonItem(stack);
            boolean isRedstone = isRedstoneItem(stack);

            if (packet.getHand() == Hand.MAIN_HAND && !isPiston && !isRedstone && InventoryUtil.serverSlot >= 0 && InventoryUtil.serverSlot < 9) {
                ItemStack serverStack = mc.player.getInventory().getStack(InventoryUtil.serverSlot);
                isPiston = isPistonItem(serverStack);
                isRedstone = isRedstoneItem(serverStack);
            }

            if (isPiston || isRedstone) {
                BlockHitResult hit = packet.getBlockHitResult();
                BlockPos target = hit.getBlockPos();
                BlockPos placed = mc.world.getBlockState(target).isReplaceable() ? target : target.offset(hit.getSide());
                if (isPiston) {
                    markMyPiston(placed);
                }
                if (isRedstone) {
                    markMyRedstone(placed);
                }
            }
        }
    }

    private void markMyPiston(BlockPos pos) {
        long expire = System.currentTimeMillis() + 60000;
        myPistons.put(pos.toImmutable(), expire);
    }

    private void markMyRedstone(BlockPos pos) {
        long expire = System.currentTimeMillis() + 60000;
        myRedstoneBlocks.put(pos.toImmutable(), expire);
    }

    private boolean isMyPistonArea(BlockPos pos) {
        Long expire = myPistons.get(pos);
        return expire != null && expire > System.currentTimeMillis();
    }

    private boolean isMyRedstoneArea(BlockPos pos) {
        Long expire = myRedstoneBlocks.get(pos);
        return expire != null && expire > System.currentTimeMillis();
    }

    private boolean isOwnProtected(BlockPos pos, TrackedKind kind) {
        if (kind == TrackedKind.REDSTONE) {
            return isMyRedstoneArea(pos) || isMyPistonArea(pos);
        }
        return isMyPistonArea(pos);
    }

    private boolean shouldPlaceForKind(TrackedKind kind) {
        return switch (kind) {
            case PISTON -> placeOnPiston.get();
            case PISTON_HEAD -> placeOnPistonHead.get();
            case REDSTONE -> placeOnRedstone.get();
        };
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (mc.player == null || mc.world == null) return;

        // 1. 単一ブロック更新パケット（0tick最速検知）
        if (event.packet instanceof BlockUpdateS2CPacket packet) {
            BlockPos pos = packet.getPos();
            BlockState oldState = mc.world.getBlockState(pos);
            BlockState newState = packet.getState();

            TrackedKind kind = classifyBlock(oldState.getBlock());
            if (kind == null) kind = trackedTargets.get(pos);

            if (kind != null && newState.isAir()) {
                if (isOwnProtected(pos, kind)) return;
                if (shouldPlaceForKind(kind)) {
                    triggerBlock(pos);
                }
            }
        }

        // 2. チャンク内複数ブロック一括更新
        if (event.packet instanceof ChunkDeltaUpdateS2CPacket packet) {
            packet.visitUpdates((pos, state) -> {
                TrackedKind kind = trackedTargets.get(pos);
                if (kind == null) return;
                if (isOwnProtected(pos, kind)) return;
                if (state.isAir() && shouldPlaceForKind(kind)) {
                    triggerBlock(pos);
                }
            });
        }

        // 3. 爆発パケット
        if (event.packet instanceof ExplosionS2CPacket packet) {
            Vec3d center = CompatUtils.getExplosionPos(packet);
            for (Map.Entry<BlockPos, TrackedKind> entry : trackedTargets.entrySet()) {
                BlockPos pos = entry.getKey();
                TrackedKind kind = entry.getValue();
                if (isOwnProtected(pos, kind)) continue;
                if (shouldPlaceForKind(kind) && pos.isWithinDistance(center, 4.5)) {
                    triggerBlock(pos);
                }
            }
        }
    }

    private TrackedKind classifyBlock(Block block) {
        if (block instanceof PistonBlock) return TrackedKind.PISTON;
        if (block instanceof PistonHeadBlock) return TrackedKind.PISTON_HEAD;
        if (isRedstoneBlock(block)) return TrackedKind.REDSTONE;
        return null;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        long now = System.currentTimeMillis();
        placementBudget = blocksPerTick.get();
        minedThisTick = false;
        renderBlocks.entrySet().removeIf(entry -> entry.getValue() < now);
        myPistons.entrySet().removeIf(entry -> entry.getValue() < now);
        myRedstoneBlocks.entrySet().removeIf(entry -> entry.getValue() < now);
        brokenCrystals.entrySet().removeIf(entry -> entry.getValue() < now);

        for (BlockPos placed : BlockUtil.placeList) {
            Block block = mc.world.getBlockState(placed).getBlock();
            if ((block instanceof PistonBlock || block instanceof PistonHeadBlock) && !myPistons.containsKey(placed)) {
                markMyPiston(placed);
            } else if (isRedstoneBlock(block) && !myRedstoneBlocks.containsKey(placed)) {
                markMyRedstone(placed);
            }
        }

        // 自分のピストンが伸ばしたヘッド座標も保護
        for (BlockPos pos : new ArrayList<>(myPistons.keySet())) {
            BlockState state = mc.world.getBlockState(pos);
            if (state.getBlock() instanceof PistonBlock) {
                myPistons.put(pos, now + 60000);
                try {
                    if (state.get(PistonBlock.EXTENDED)) {
                        BlockPos headPos = pos.offset(CompatUtils.getFacing(state));
                        markMyPiston(headPos);
                    }
                } catch (Exception ignored) {}
            } else if (state.getBlock() instanceof PistonHeadBlock) {
                myPistons.put(pos, now + 60000);
            }
        }
        for (BlockPos pos : new ArrayList<>(myRedstoneBlocks.keySet())) {
            if (isRedstoneBlock(mc.world.getBlockState(pos).getBlock())) {
                myRedstoneBlocks.put(pos, now + 60000);
            }
        }

        BlockPos playerPos = mc.player.getBlockPos();
        int r = (int) Math.ceil(range.get());
        Map<BlockPos, TrackedKind> currentTargets = new HashMap<>();

        for (BlockPos pos : BlockPos.iterate(playerPos.add(-r, -r, -r), playerPos.add(r, r, r))) {
            BlockState state = mc.world.getBlockState(pos);
            Block block = state.getBlock();

            if (block instanceof PistonBlock) {
                BlockPos immPos = pos.toImmutable();
                currentTargets.put(immPos, TrackedKind.PISTON);

                Direction facing = CompatUtils.getFacing(state);
                BlockPos pushZone = findPushZone(immPos, facing, state);

                try {
                    if (state.get(PistonBlock.EXTENDED)) {
                        currentTargets.put(pushZone.toImmutable(), TrackedKind.PISTON_HEAD);
                    }
                } catch (Exception ignored) {}

                // Coyduck AntiPiston: 敵ピストンが自分の方を向いている場合のクリスタル破壊＆事前ブロック
                if (!isMyPistonArea(immPos) && pushZone != null && isAimedAtPlayer(pushZone, facing)) {
                    boolean imminent = state.get(PistonBlock.EXTENDED) || isPistonPowered(immPos, facing);
                    if (render.get()) renderBlocks.put(immPos, now + renderTime.get());
                    if (breakCrystals.get()) {
                        breakCrystalsNear(pushZone, imminent);
                    }
                    if (preBlock.get() && mc.world.getBlockState(pushZone).isReplaceable()) {
                        triggerBlock(pushZone);
                    }
                    mineThreat(immPos, facing, imminent);
                }
            } else if (block instanceof PistonHeadBlock) {
                currentTargets.put(pos.toImmutable(), TrackedKind.PISTON_HEAD);
            } else if (isRedstoneBlock(block)) {
                currentTargets.put(pos.toImmutable(), TrackedKind.REDSTONE);
            }
        }

        // 前tickに存在していたが消滅した敵ブロックを検出して防衛
        for (Map.Entry<BlockPos, TrackedKind> entry : trackedTargets.entrySet()) {
            BlockPos pos = entry.getKey();
            TrackedKind kind = entry.getValue();

            if (!currentTargets.containsKey(pos)) {
                if (isOwnProtected(pos, kind)) continue;
                if (!shouldPlaceForKind(kind)) continue;

                if (kind == TrackedKind.PISTON_HEAD) {
                    boolean isJustRetracted = false;
                    for (Map.Entry<BlockPos, TrackedKind> curr : currentTargets.entrySet()) {
                        if (curr.getValue() == TrackedKind.PISTON) {
                            BlockState state = mc.world.getBlockState(curr.getKey());
                            if (state.getBlock() instanceof PistonBlock) {
                                Direction facing = CompatUtils.getFacing(state);
                                if (curr.getKey().offset(facing).equals(pos)) {
                                    isJustRetracted = true;
                                    break;
                                }
                            }
                        }
                    }
                    if (isJustRetracted) continue;
                }

                if (mc.world.getBlockState(pos).isReplaceable()) {
                    triggerBlock(pos);
                }
            }
        }

        trackedTargets.clear();
        trackedTargets.putAll(currentTargets);
    }

    private BlockPos findPushZone(BlockPos pistonPos, Direction facing, BlockState pistonState) {
        if (pistonState.get(PistonBlock.EXTENDED)) return pistonPos.offset(facing);
        BlockPos pos = pistonPos.offset(facing);
        for (int moved = 0; moved <= 12; moved++) {
            if (mc.world.isOutOfHeightLimit(pos)) return null;
            BlockState state = mc.world.getBlockState(pos);
            if (state.isReplaceable() || state.getPistonBehavior() == PistonBehavior.DESTROY) return pos.toImmutable();
            if (moved == 12 || !isMovableByPiston(pos, state)) return null;
            pos = pos.offset(facing);
        }
        return null;
    }

    private boolean isMovableByPiston(BlockPos pos, BlockState state) {
        if (state.isAir() || state.getHardness(mc.world, pos) < 0 || state.hasBlockEntity()
            || state.getPistonBehavior() == PistonBehavior.BLOCK) return false;
        return !(state.getBlock() instanceof PistonBlock && state.get(PistonBlock.EXTENDED));
    }

    private boolean isAimedAtPlayer(BlockPos pushZone, Direction facing) {
        if (mc.player == null) return false;
        Box playerBox = mc.player.getBoundingBox().expand(0.6);
        return playerBox.intersects(new Box(pushZone)) || playerBox.intersects(new Box(pushZone.offset(facing)));
    }

    private boolean isPistonPowered(BlockPos piston, Direction facing) {
        for (Direction direction : Direction.values()) {
            if (direction != facing && mc.world.isEmittingRedstonePower(piston.offset(direction), direction)) return true;
        }
        if (mc.world.isEmittingRedstonePower(piston, Direction.DOWN)) return true;

        BlockPos above = piston.up();
        for (Direction direction : Direction.values()) {
            if (direction != Direction.DOWN && mc.world.isEmittingRedstonePower(above.offset(direction), direction)) return true;
        }
        return false;
    }

    private boolean hasSpareOffhandTotem() {
        if (!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return false;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) return true;
        }
        return false;
    }

    private void breakCrystalsNear(BlockPos centerPos, boolean imminent) {
        if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null) return;
        Box searchBox = new Box(centerPos).expand(1.5);
        long now = System.currentTimeMillis();

        for (Entity entity : mc.world.getOtherEntities(mc.player, searchBox)) {
            if (entity instanceof EndCrystalEntity crystal) {
                Long cooldown = brokenCrystals.get(crystal.getId());
                if (cooldown != null && cooldown > now) continue;

                float selfDamage = DamageUtils.crystalDamage(mc.player, CompatUtils.getEntityPos(crystal));
                float health = mc.player.getHealth() + mc.player.getAbsorptionAmount();
                if (!Float.isFinite(selfDamage)) continue;
                if (selfDamage >= health - 1.5f && (!popIfPushed.get() || !imminent || !hasSpareOffhandTotem())) continue;

                if (rotate.get()) Rotation.snapAt(crystal.getBoundingBox().getCenter());
                mc.getNetworkHandler().sendPacket(PlayerInteractEntityC2SPacket.attack(crystal, mc.player.isSneaking()));
                if (swing.get()) mc.player.swingHand(Hand.MAIN_HAND);
                if (rotate.get()) Rotation.snapBack();
                brokenCrystals.put(crystal.getId(), now + 150L);
            }
        }
    }

    private void mineThreat(BlockPos pistonPos, Direction facing, boolean imminent) {
        if (!mine.get() || !imminent || minedThisTick || mc.player.isUsingItem()) return;

        List<BlockPos> targets = new ArrayList<>();
        targets.add(pistonPos);
        BlockPos above = pistonPos.up();
        for (Direction direction : Direction.values()) {
            if (direction != facing) targets.add(pistonPos.offset(direction));
            if (direction != Direction.DOWN) targets.add(above.offset(direction));
        }

        for (BlockPos pos : targets) {
            if (pos.equals(pistonPos) && isMyPistonArea(pos)) continue;
            if (isMyRedstoneArea(pos) || isMyPistonArea(pos)) continue;
            if (mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos)) > Math.pow(range.get() + 0.5, 2)) continue;

            BlockState state = mc.world.getBlockState(pos);
            if (!pos.equals(pistonPos) && (!isRedstoneBlock(state.getBlock()) || !state.emitsRedstonePower())) continue;
            if (!BlockUtils.canBreak(pos)) continue;
            BlockUtils.breakBlock(pos, rotate.get());
            minedThisTick = true;
            return;
        }
    }

    private void triggerBlock(BlockPos pos) {
        if (mc.player == null || mc.world == null) return;
        if (placementBudget <= 0) return;
        if (!mc.world.getBlockState(pos).isReplaceable()) return;
        if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos)) > range.get() + 0.5) return;

        if (mc.player.getBoundingBox().intersects(new Box(pos))) return;

        for (Entity entity : mc.world.getOtherEntities(null, new Box(pos))) {
            if (!(entity instanceof EndCrystalEntity) && !entity.isSpectator()) {
                return;
            }
        }

        if (placeBlock(pos)) {
            placementBudget--;
            renderBlocks.put(pos.toImmutable(), System.currentTimeMillis() + renderTime.get());
            if (chatInfo.get()) {
                info("§d[AntiPiston] §fブロックを設置して防御しました (%d, %d, %d)", pos.getX(), pos.getY(), pos.getZ());
            }
        }
    }

    private BlockHitResult getPlacementHitResult(BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = pos.offset(dir);
            BlockState state = mc.world.getBlockState(neighbor);
            if (!state.isReplaceable() && state.isSolid()) {
                Direction sideToClick = dir.getOpposite();
                Vec3d hitVec = Vec3d.ofCenter(neighbor).add(
                    sideToClick.getOffsetX() * 0.5,
                    sideToClick.getOffsetY() * 0.5,
                    sideToClick.getOffsetZ() * 0.5
                );
                return new BlockHitResult(hitVec, sideToClick, neighbor, false);
            }
        }

        if (airPlace.get()) {
            return new BlockHitResult(Vec3d.ofCenter(pos), Direction.DOWN, pos, false);
        }

        return null;
    }

    private boolean isAllowedBlock(Item item) {
        if (!(item instanceof BlockItem bi)) return false;
        List<Block> list = blocks.get();
        if (list == null || list.isEmpty()) return item == Items.OBSIDIAN;
        return list.contains(bi.getBlock());
    }

    private Block getFallbackDisplayBlock(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem bi) return bi.getBlock();
        return Blocks.OBSIDIAN;
    }

    private boolean placeBlock(BlockPos pos) {
        if (mc.player == null || mc.world == null) return false;

        BlockHitResult hit = getPlacementHitResult(pos);
        if (hit == null) return false;

        if (isAllowedBlock(mc.player.getOffHandStack().getItem())) {
            int seq = getNextSeq();
            if (rotate.get()) Rotation.snapAt(hit.getPos());
            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.OFF_HAND, hit, seq));
            if (rotate.get()) Rotation.snapBack();
            if (swing.get()) mc.player.swingHand(Hand.OFF_HAND);
            if (clientState.get()) mc.world.setBlockState(pos, getFallbackDisplayBlock(mc.player.getOffHandStack()).getDefaultState(), 3);
            return true;
        }

        if (isAllowedBlock(mc.player.getMainHandStack().getItem())) {
            int seq = getNextSeq();
            if (rotate.get()) Rotation.snapAt(hit.getPos());
            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, seq));
            if (rotate.get()) Rotation.snapBack();
            if (swing.get()) mc.player.swingHand(Hand.MAIN_HAND);
            if (clientState.get()) mc.world.setBlockState(pos, getFallbackDisplayBlock(mc.player.getMainHandStack()).getDefaultState(), 3);
            return true;
        }

        int hotbarSlot = findBlockHotbar();
        if (hotbarSlot != -1) {
            executeSwapAndPlace(pos, hit, hotbarSlot);
            return true;
        }

        if (inventorySwap.get()) {
            int invSlot = findBlockInventory();
            if (invSlot != -1 && mc.interactionManager != null) {
                int currentHotbarSlot = CompatUtils.getSelectedSlot(mc.player.getInventory());
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, invSlot, currentHotbarSlot, SlotActionType.SWAP, mc.player);
                executeSwapAndPlace(pos, hit, currentHotbarSlot);
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, invSlot, currentHotbarSlot, SlotActionType.SWAP, mc.player);
                return true;
            }
        }

        return false;
    }

    private void executeSwapAndPlace(BlockPos pos, BlockHitResult hit, int slot) {
        int originalSlot = CompatUtils.getSelectedSlot(mc.player.getInventory());
        int seq = getNextSeq();
        Block displayBlock = getFallbackDisplayBlock(mc.player.getInventory().getStack(slot));

        if (swapMode.get() == SwapMode.SilentOffhand) {
            SwapSession.spoofSlot(slot);
            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));

            if (rotate.get()) Rotation.snapAt(hit.getPos());
            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.OFF_HAND, hit, seq));
            if (rotate.get()) Rotation.snapBack();

            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
            SwapSession.spoofSlot(originalSlot);

            if (swing.get()) mc.player.swingHand(Hand.OFF_HAND);
        } else if (swapMode.get() == SwapMode.SilentMainhand) {
            SwapSession.spoofSlot(slot);
            if (rotate.get()) Rotation.snapAt(hit.getPos());
            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, seq));
            if (rotate.get()) Rotation.snapBack();
            SwapSession.spoofSlot(originalSlot);

            if (swing.get()) mc.player.swingHand(Hand.MAIN_HAND);
        } else {
            InvUtils.swap(slot, true);
            if (rotate.get()) Rotation.snapAt(hit.getPos());
            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, seq));
            if (rotate.get()) Rotation.snapBack();
            if (swing.get()) mc.player.swingHand(Hand.MAIN_HAND);
            InvUtils.swapBack();
        }

        if (clientState.get()) {
            mc.world.setBlockState(pos, displayBlock.getDefaultState(), 3);
        }
    }

    private int getNextSeq() {
        if (mc.world instanceof ClientWorldAccessor accessor) {
            return accessor.griefkit$getPendingUpdateManager().incrementSequence().getSequence();
        }
        return 0;
    }

    private int findBlockHotbar() {
        if (mc.player == null) return -1;
        List<Block> preferred = blocks.get();
        if (preferred != null && !preferred.isEmpty()) {
            for (Block target : preferred) {
                for (int i = 0; i < 9; i++) {
                    ItemStack stack = mc.player.getInventory().getStack(i);
                    if (stack.getItem() instanceof BlockItem bi && bi.getBlock() == target) {
                        return i;
                    }
                }
            }
        }
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.OBSIDIAN) {
                return i;
            }
        }
        return -1;
    }

    private int findBlockInventory() {
        if (mc.player == null) return -1;
        List<Block> preferred = blocks.get();
        if (preferred != null && !preferred.isEmpty()) {
            for (Block target : preferred) {
                for (int i = 9; i < 36; i++) {
                    ItemStack stack = mc.player.getInventory().getStack(i);
                    if (stack.getItem() instanceof BlockItem bi && bi.getBlock() == target) {
                        return i;
                    }
                }
            }
        }
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.OBSIDIAN) {
                return i;
            }
        }
        return -1;
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (!render.get() || renderBlocks.isEmpty()) return;

        for (BlockPos pos : renderBlocks.keySet()) {
            event.renderer.box(pos, sideColor.get(), lineColor.get(), shapeMode.get(), 0);
        }
    }
}
