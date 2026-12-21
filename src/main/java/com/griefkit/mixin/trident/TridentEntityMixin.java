package com.griefkit.mixin.trident;

import com.griefkit.modules.trident.TridentRotation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Feeds the trident's silent look into the client-side elytra physics so the
 * prediction follows the rotation the server is told about.
 */
@Mixin(Entity.class)
public abstract class TridentEntityMixin {
    @WrapOperation(
        method = {"updateVelocity"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getYaw()F")
    )
    private float trident$velocityYaw(Entity self, Operation<Float> original) {
        if ((Object) this != MeteorClient.mc.player) return original.call(self);
        Float yaw = TridentRotation.get().getMovementYaw();
        return yaw == null ? original.call(self) : yaw;
    }

    @WrapOperation(
        method = {"getRotationVector()Lnet/minecraft/util/math/Vec3d;"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getYaw()F")
    )
    private float trident$rotationVectorYaw(Entity self, Operation<Float> original) {
        if ((Object) this != MeteorClient.mc.player) return original.call(self);
        Float yaw = TridentRotation.get().getMovementYaw();
        return yaw == null ? original.call(self) : yaw;
    }

    @WrapOperation(
        method = {"getRotationVector()Lnet/minecraft/util/math/Vec3d;"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getPitch()F")
    )
    private float trident$rotationVectorPitch(Entity self, Operation<Float> original) {
        if ((Object) this != MeteorClient.mc.player) return original.call(self);
        Float pitch = TridentRotation.get().getMovementPitch();
        return pitch == null ? original.call(self) : pitch;
    }

    @WrapOperation(
        method = {"getRotationVec(F)Lnet/minecraft/util/math/Vec3d;"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getYaw(F)F")
    )
    private float trident$rotationVecYaw(Entity self, float tickDelta, Operation<Float> original) {
        if ((Object) this != MeteorClient.mc.player) return original.call(self, tickDelta);
        Float yaw = TridentRotation.get().getMovementYaw();
        return yaw == null ? original.call(self, tickDelta) : yaw;
    }

    @WrapOperation(
        method = {"getRotationVec(F)Lnet/minecraft/util/math/Vec3d;"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getPitch(F)F")
    )
    private float trident$rotationVecPitch(Entity self, float tickDelta, Operation<Float> original) {
        if ((Object) this != MeteorClient.mc.player) return original.call(self, tickDelta);
        Float pitch = TridentRotation.get().getMovementPitch();
        return pitch == null ? original.call(self, tickDelta) : pitch;
    }
}
