package com.griefkit.mixin;

import com.griefkit.utils.rotation.Rotation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * LeavesHack-style silent rotation for outgoing movement packets: captures the
 * real camera angles at the start of sendMovementPackets, substitutes the
 * active target while rotating, and clears the rotation flag at the end.
 */
@Mixin(ClientPlayerEntity.class)
public abstract class RotationClientPlayerEntityMixin {
    @Inject(method = "sendMovementPackets", at = @At("HEAD"))
    private void griefkit$captureRotation(CallbackInfo ci) {
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        Rotation.rotationYaw = self.getYaw();
        Rotation.rotationPitch = self.getPitch();
    }

    @Inject(method = "sendMovementPackets", at = @At("TAIL"))
    private void griefkit$resetRotation(CallbackInfo ci) {
        Rotation.rotation = false;
    }

    @ModifyExpressionValue(
        method = "sendMovementPackets",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getYaw()F")
    )
    private float griefkit$replaceYaw(float original) {
        return Rotation.rotation ? Rotation.targetYaw : original;
    }

    @ModifyExpressionValue(
        method = "sendMovementPackets",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;getPitch()F")
    )
    private float griefkit$replacePitch(float original) {
        return Rotation.rotation ? Rotation.targetPitch : original;
    }
}
