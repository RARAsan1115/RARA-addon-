package com.griefkit.mixin;

import com.griefkit.modules.DoubleMine;
import com.griefkit.modules.KekMine;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {

    @Inject(method = "attackBlock", at = @At("HEAD"), cancellable = true)
    private void onAttackBlock(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (DoubleMine.INSTANCE != null && DoubleMine.INSTANCE.isActive()) {
            DoubleMine.INSTANCE.addTarget(pos);
            cir.setReturnValue(true);
            return;
        }
        KekMine kekMine = Modules.get().get(KekMine.class);
        if (kekMine != null && kekMine.isActive() && !MinecraftClient.getInstance().player.isCreative() && kekMine.passesListFilter(pos)) {
            // Insta-mineable blocks are broken vanilla-style inside instantKekBlock (no fast-break packets);
            // only progressive breaks use KekMine's START-offset machinery. Under silent-swap the held item
            // isn't the tool, so vanilla's held-item canInstaBreak misses these - check our best tool too.
            if (KekMine.heldInstaBreaks(pos) || (kekMine.canSilentSwap() && KekMine.bestToolInstaBreaks(pos)))
                KekMine.instantKekBlock(pos);
            else kekMine.onStartBreakingBlock(pos);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "updateBlockBreakingProgress", at = @At("HEAD"), cancellable = true)
    private void onUpdateBlockBreakingProgress(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (DoubleMine.INSTANCE != null && DoubleMine.INSTANCE.isActive() && DoubleMine.INSTANCE.isTargeted(pos)) {
            cir.setReturnValue(true);
            return;
        }
        KekMine kekMine = Modules.get().get(KekMine.class);
        if (kekMine != null && kekMine.isActive() && !MinecraftClient.getInstance().player.isCreative() && kekMine.passesListFilter(pos)) {
            // Insta-mineable blocks are broken vanilla-style; only progressive breaks use KekMine. Under
            // silent-swap the held item isn't the tool, so also check our best tool for insta-breakability.
            if (KekMine.heldInstaBreaks(pos) || (kekMine.canSilentSwap() && KekMine.bestToolInstaBreaks(pos)))
                KekMine.instantKekBlock(pos);
            else kekMine.onStartBreakingBlock(pos);
            cir.setReturnValue(true);
        }
    }
}
