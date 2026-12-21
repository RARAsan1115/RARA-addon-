package com.griefkit.mixin.trident;

import com.griefkit.modules.trident.TridentChestSwap;
import com.griefkit.modules.trident.TridentRotation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.data.TrackedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies the trident's silent look to outgoing movement packets and keeps the
 * client-side glide alive while the chest-swap trick has the elytra off.
 */
@Mixin(ClientPlayerEntity.class)
public abstract class TridentClientPlayerEntityMixin {
    @ModifyExpressionValue(
        method = {"sendMovementPackets"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getYaw()F")
    )
    private float trident$sentYaw(float original) {
        TridentRotation rotation = TridentRotation.get();
        return rotation.isRotating() ? rotation.getSentYaw() : original;
    }

    @ModifyExpressionValue(
        method = {"sendMovementPackets"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getPitch()F")
    )
    private float trident$sentPitch(float original) {
        TridentRotation rotation = TridentRotation.get();
        return rotation.isRotating() ? rotation.getSentPitch() : original;
    }

    @Inject(method = {"onTrackedDataSet"}, at = @At("TAIL"))
    private void trident$holdGlideClear(TrackedData<?> data, CallbackInfo ci) {
        if (!TridentChestSwap.holdsGlideClear()) return;
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        if (self.isOnGround()) return;
        if (!self.isGliding()) self.startGliding();
        if (self.getPose() != EntityPose.GLIDING) self.setPose(EntityPose.GLIDING);
    }
}
