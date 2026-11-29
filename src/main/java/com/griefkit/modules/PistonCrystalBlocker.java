package com.griefkit.modules;

import com.griefkit.GriefKit;
import com.griefkit.helpers.gooner.SwapSession;
import com.griefkit.mixin.ClientWorldAccessor;
import com.griefkit.utils.entity.InventoryUtil;
import com.griefkit.utils.world.BlockUtil;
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
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PistonCrystalBlocker extends Module {
    public enum SwapMode {
        SilentOffhand,   // オフハンドサイレントスワップ（AirPlace方式）
        SilentMainhand,  // メインハンドスロット偽装（高速・同期ズレなし）
        Normal           // 通常スワップ（InvUtils）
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

    private final Setting<SwapMode> swapMode = sgGeneral.add(new EnumSetting.Builder<SwapMode>()
        .name("swap-mode")
        .description("設置時のスワップ方式")
        .defaultValue(SwapMode.SilentOffhand)
        .build()
    );

    private final Setting<Boolean> targetPistons = sgGeneral.add(new BoolSetting.Builder()
        .name("target-pistons")
        .description("ピストン本体が破壊された時に黒曜石を置く")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> targetHeads = sgGeneral.add(new BoolSetting.Builder()
        .name("target-heads")
        .description("ピストンのヘッド（伸びた部分）が破壊された時に黒曜石を置く")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> airPlace = sgGeneral.add(new BoolSetting.Builder()
        .name("air-place")
        .description("周囲に足場がない場合でも空中に直接黒曜石を設置する（AirPlaceパケット）")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> inventorySwap = sgGeneral.add(new BoolSetting.Builder()
        .name("inventory-swap")
        .description("ホットバーに黒曜石がない場合、インベントリ内から自動で一時スワップして設置")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> clientState = sgGeneral.add(new BoolSetting.Builder()
        .name("client-placement")
        .description("パケット送信直後にクライアント側のブロックを即座に黒曜石に更新して保護")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> swing = sgGeneral.add(new BoolSetting.Builder()
        .name("swing")
        .description("設置時に腕を振る")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> chatInfo = sgGeneral.add(new BoolSetting.Builder()
        .name("chat-info")
        .description("黒曜石を設置して防御した際にチャット通知を表示する")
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

    // 自分が置いたピストンおよびその周辺エリアの保護キャッシュ（pos -> 有効期限タイムスタンプ）
    private final Map<BlockPos, Long> myPistons = new ConcurrentHashMap<>();

    // 直近に存在していたピストン位置のキャッシュ（pos -> isHead）
    private final Map<BlockPos, Boolean> trackedPistons = new ConcurrentHashMap<>();

    // 描画用の座標と期限
    private final Map<BlockPos, Long> renderBlocks = new ConcurrentHashMap<>();

    public PistonCrystalBlocker() {
        super(GriefKit.RARASAN1115, "piston-crystal-blocker", "AirPlace方式とオフハンドサイレントスワップにより、PistonCrystal攻撃時に最速で黒曜石を設置して防ぎます。");
    }

    @Override
    public void onActivate() {
        myPistons.clear();
        trackedPistons.clear();
        renderBlocks.clear();
    }

    @Override
    public void onDeactivate() {
        myPistons.clear();
        trackedPistons.clear();
        renderBlocks.clear();
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (mc.player == null || mc.world == null) return;

        // 自分がブロックを設置したパケットを検知
        if (event.packet instanceof PlayerInteractBlockC2SPacket packet) {
            boolean isPiston = false;

            // 1. メインハンドまたはオフハンドのアイテム判定
            if (mc.player.getMainHandStack().getItem() instanceof BlockItem bi && bi.getBlock() instanceof PistonBlock) {
                isPiston = true;
            } else if (mc.player.getOffHandStack().getItem() instanceof BlockItem bi && bi.getBlock() instanceof PistonBlock) {
                isPiston = true;
            } else if (InventoryUtil.serverSlot >= 0 && InventoryUtil.serverSlot < 9) {
                // 2. モジュールによるサーバー偽装スロットの判定
                ItemStack serverStack = mc.player.getInventory().getStack(InventoryUtil.serverSlot);
                if (serverStack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof PistonBlock) {
                    isPiston = true;
                }
            }

            // ピストンの設置、またはGriefKitの配置リストに登録されている場合は自分のピストンとして登録
            if (isPiston) {
                BlockHitResult hit = packet.getBlockHitResult();
                BlockPos target = hit.getBlockPos();
                BlockPos placed = mc.world.getBlockState(target).isReplaceable() ? target : target.offset(hit.getSide());
                markMyPiston(placed);
                markMyPiston(target);
            }
        }

        // 自分がピストンを採掘・破壊しようとした場合も自分のピストンとしてマーク
        if (event.packet instanceof PlayerActionC2SPacket packet) {
            if (packet.getAction() == PlayerActionC2SPacket.Action.START_DESTROY_BLOCK) {
                BlockPos target = packet.getPos();
                BlockState state = mc.world.getBlockState(target);
                if (state.getBlock() instanceof PistonBlock || state.getBlock() instanceof PistonHeadBlock) {
                    markMyPiston(target);
                }
            }
        }
    }

    private void markMyPiston(BlockPos pos) {
        long expire = System.currentTimeMillis() + 60000; // 60秒間完全保護
        myPistons.put(pos.toImmutable(), expire);
        for (Direction dir : Direction.values()) {
            myPistons.put(pos.offset(dir).toImmutable(), expire);
        }
    }

    private boolean isMyPistonArea(BlockPos pos) {
        Long expire = myPistons.get(pos);
        if (expire != null && expire > System.currentTimeMillis()) {
            return true;
        }
        for (Direction dir : Direction.values()) {
            Long neighborExpire = myPistons.get(pos.offset(dir));
            if (neighborExpire != null && neighborExpire > System.currentTimeMillis()) {
                return true;
            }
        }
        return false;
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (mc.player == null || mc.world == null) return;

        // 1. 単一ブロック更新パケット（ピストン破壊の0tick最速検知）
        if (event.packet instanceof BlockUpdateS2CPacket packet) {
            BlockPos pos = packet.getPos();
            if (isMyPistonArea(pos)) {
                return; // 自分のピストンエリアは絶対に置かない
            }

            BlockState oldState = mc.world.getBlockState(pos);
            BlockState newState = packet.getState();

            boolean wasPiston = (oldState.getBlock() instanceof PistonBlock && targetPistons.get()) ||
                (oldState.getBlock() instanceof PistonHeadBlock && targetHeads.get()) ||
                trackedPistons.containsKey(pos);

            if (wasPiston && newState.isAir()) {
                triggerBlock(pos);
            }
        }

        // 2. チャンク内複数ブロック一括更新（クリスタル起爆等でピストン＋ヘッド＋他が同時に消えた場合）
        if (event.packet instanceof ChunkDeltaUpdateS2CPacket packet) {
            packet.visitUpdates((pos, state) -> {
                if (isMyPistonArea(pos)) {
                    return; // 自分のピストンは除外
                }

                if (state.isAir() && trackedPistons.containsKey(pos)) {
                    triggerBlock(pos);
                }
            });
        }

        // 3. 爆発パケット（クリスタル起爆直後の周囲ピストン即時防衛）
        if (event.packet instanceof ExplosionS2CPacket packet) {
            Vec3d center = com.griefkit.utils.CompatUtils.getExplosionPos(packet);
            for (BlockPos pos : trackedPistons.keySet()) {
                if (isMyPistonArea(pos)) continue;
                if (pos.isWithinDistance(center, 4.5)) {
                    triggerBlock(pos);
                }
            }
        }
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        long now = System.currentTimeMillis();

        // 描画キャッシュの期限切れ削除
        renderBlocks.entrySet().removeIf(entry -> entry.getValue() < now);

        // 自分のピストンの期限切れ削除
        myPistons.entrySet().removeIf(entry -> entry.getValue() < now);

        // GriefKit等のPistonCrystalが配置したブロックも自動保護
        for (BlockPos placed : BlockUtil.placeList) {
            markMyPiston(placed);
        }

        // 自分のピストンがヘッドを伸ばした場合もそのヘッド座標を保護
        for (BlockPos pos : new ArrayList<>(myPistons.keySet())) {
            BlockState state = mc.world.getBlockState(pos);
            if (state.getBlock() instanceof PistonBlock) {
                try {
                    if (state.get(PistonBlock.EXTENDED)) {
                        BlockPos headPos = pos.offset(com.griefkit.utils.CompatUtils.getFacing(state));
                        markMyPiston(headPos);
                    }
                } catch (Exception ignored) {}
            }
        }

        // 周辺のピストンをスキャンして追跡
        BlockPos playerPos = mc.player.getBlockPos();
        int r = (int) Math.ceil(range.get());

        Map<BlockPos, Boolean> currentPistons = new HashMap<>();

        for (BlockPos pos : BlockPos.iterate(playerPos.add(-r, -r, -r), playerPos.add(r, r, r))) {
            BlockState state = mc.world.getBlockState(pos);
            Block block = state.getBlock();

            if (block instanceof PistonBlock) {
                currentPistons.put(pos.toImmutable(), false);
                try {
                    if (state.get(PistonBlock.EXTENDED)) {
                        BlockPos headPos = pos.offset(com.griefkit.utils.CompatUtils.getFacing(state));
                        currentPistons.put(headPos.toImmutable(), true);
                    }
                } catch (Exception ignored) {}
            } else if (block instanceof PistonHeadBlock) {
                currentPistons.put(pos.toImmutable(), true);
            }
        }

        // 前tickに存在していたが消滅した敵ピストンを検出して防衛
        for (Map.Entry<BlockPos, Boolean> entry : trackedPistons.entrySet()) {
            BlockPos pos = entry.getKey();
            boolean isHead = entry.getValue();

            if (!currentPistons.containsKey(pos)) {
                // 自分のピストンの場合は完全に無視
                if (isMyPistonArea(pos)) {
                    continue;
                }

                if (isHead) {
                    // ヘッドが引っ込んだだけの場合は除外
                    boolean isJustRetracted = false;
                    for (Map.Entry<BlockPos, Boolean> currentEntry : currentPistons.entrySet()) {
                        BlockPos alivePos = currentEntry.getKey();
                        BlockState state = mc.world.getBlockState(alivePos);
                        if (state.getBlock() instanceof PistonBlock) {
                            try {
                                Direction facing = com.griefkit.utils.CompatUtils.getFacing(state);
                                if (alivePos.offset(facing).equals(pos)) {
                                    isJustRetracted = true;
                                    break;
                                }
                            } catch (Exception ignored) {}
                        }
                    }
                    if (isJustRetracted) continue;
                }

                if (isHead && !targetHeads.get()) continue;
                if (!isHead && !targetPistons.get()) continue;

                if (mc.world.getBlockState(pos).isReplaceable()) {
                    triggerBlock(pos);
                }
            }
        }

        trackedPistons.clear();
        trackedPistons.putAll(currentPistons);
    }

    private void triggerBlock(BlockPos pos) {
        if (mc.player == null || mc.world == null) return;

        // 自分のピストンまたはその隣接ブロックには絶対に設置しない
        if (isMyPistonArea(pos)) {
            return;
        }

        // 距離チェック
        if (mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > range.get() * range.get()) {
            return;
        }

        // 対象位置が設置可能（空気・水・火など）かチェック
        if (!mc.world.getBlockState(pos).isReplaceable()) {
            return;
        }

        // 黒曜石の設置を実行
        if (placeObsidian(pos)) {
            renderBlocks.put(pos.toImmutable(), System.currentTimeMillis() + renderTime.get());
            if (chatInfo.get()) {
                info("敵のPistonCrystalを防御: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + " に黒曜石を設置しました");
            }
        }
    }

    /**
     * サーバーが受理する最適なBlockHitResultを生成（隣接固体ブロック優先 ＋ AirPlaceフォールバック）
     */
    private BlockHitResult getPlacementHitResult(BlockPos pos) {
        // 1. 周囲の固体ブロック（足場・壁・床）をクリックする合法パケット（全サーバーで確実に設置可能）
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

        // 2. 周囲に足場がない完全な空中（AirPlaceパケット）
        if (airPlace.get()) {
            return new BlockHitResult(Vec3d.ofCenter(pos), Direction.DOWN, pos, false);
        }

        return null;
    }

    /**
     * 黒曜石の設置実行
     */
    private boolean placeObsidian(BlockPos pos) {
        if (mc.player == null || mc.world == null) return false;

        BlockHitResult hit = getPlacementHitResult(pos);
        if (hit == null) return false;

        // 1. オフハンドにすでに黒曜石がある場合
        if (mc.player.getOffHandStack().getItem() == Items.OBSIDIAN) {
            int seq = getNextSeq();
            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.OFF_HAND, hit, seq));
            if (swing.get()) mc.player.swingHand(Hand.OFF_HAND);
            if (clientState.get()) mc.world.setBlockState(pos, Blocks.OBSIDIAN.getDefaultState(), 3);
            return true;
        }

        // 2. メインハンドにすでに黒曜石を持っている場合
        if (mc.player.getMainHandStack().getItem() == Items.OBSIDIAN) {
            int seq = getNextSeq();
            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, seq));
            if (swing.get()) mc.player.swingHand(Hand.MAIN_HAND);
            if (clientState.get()) mc.world.setBlockState(pos, Blocks.OBSIDIAN.getDefaultState(), 3);
            return true;
        }

        // 3. ホットバー（0〜8）から黒曜石を検索して設置
        int obsidianHotbarSlot = findObsidianHotbar();
        if (obsidianHotbarSlot != -1) {
            executeSwapAndPlace(pos, hit, obsidianHotbarSlot);
            return true;
        }

        // 4. インベントリ（9〜35）から黒曜石をスワップして設置（オプション有効時）
        if (inventorySwap.get()) {
            int invSlot = findObsidianInventory();
            if (invSlot != -1 && mc.interactionManager != null) {
                int currentHotbarSlot = com.griefkit.utils.CompatUtils.getSelectedSlot(mc.player.getInventory());

                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, invSlot, currentHotbarSlot, SlotActionType.SWAP, mc.player);
                executeSwapAndPlace(pos, hit, currentHotbarSlot);
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, invSlot, currentHotbarSlot, SlotActionType.SWAP, mc.player);
                return true;
            }
        }

        return false;
    }

    private void executeSwapAndPlace(BlockPos pos, BlockHitResult hit, int slot) {
        int originalSlot = com.griefkit.utils.CompatUtils.getSelectedSlot(mc.player.getInventory());

        int seq = getNextSeq();

        if (swapMode.get() == SwapMode.SilentOffhand) {
            // AirPlace方式：サーバー上のみオフハンドへスワップして設置
            SwapSession.spoofSlot(slot);
            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));

            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.OFF_HAND, hit, seq));

            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
            SwapSession.spoofSlot(originalSlot);

            if (swing.get()) mc.player.swingHand(Hand.OFF_HAND);
        } else if (swapMode.get() == SwapMode.SilentMainhand) {
            // パケット偽装方式：メインハンドのスロット番号のみをサーバー側で偽装
            SwapSession.spoofSlot(slot);
            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, seq));
            SwapSession.spoofSlot(originalSlot);

            if (swing.get()) mc.player.swingHand(Hand.MAIN_HAND);
        } else {
            // 通常スワップ方式
            InvUtils.swap(slot, true);
            mc.player.networkHandler.sendPacket(new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, seq));
            if (swing.get()) mc.player.swingHand(Hand.MAIN_HAND);
            InvUtils.swapBack();
        }

        // クライアント側で即時反映
        if (clientState.get()) {
            mc.world.setBlockState(pos, Blocks.OBSIDIAN.getDefaultState(), 3);
        }
    }

    private int getNextSeq() {
        if (mc.world instanceof ClientWorldAccessor accessor) {
            return accessor.griefkit$getPendingUpdateManager().incrementSequence().getSequence();
        }
        return 0;
    }

    private int findObsidianHotbar() {
        if (mc.player == null) return -1;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.OBSIDIAN) {
                return i;
            }
        }
        return -1;
    }

    private int findObsidianInventory() {
        if (mc.player == null) return -1;
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.OBSIDIAN) {
                return i;
            }
        }
        return -1;
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (mc.world == null || !render.get() || renderBlocks.isEmpty()) return;

        for (BlockPos pos : renderBlocks.keySet()) {
            event.renderer.box(pos, sideColor.get(), lineColor.get(), shapeMode.get(), 0);
        }
    }
}
