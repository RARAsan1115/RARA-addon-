package com.griefkit.mixin;

import com.griefkit.utils.rotation.Rotation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Sprint-jump boost should follow the silent rotation yaw when move-fix is on.
 */
@Mixin(LivingEntity.class)
public class RotationLivingEntityMixin {
    @ModifyExpressionValue(
        method = "jump",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getYaw()F")
    )
    private float griefkit$jumpYaw(float original) {
        if (Rotation.moveFix && Rotation.rotation) {
            return Rotation.targetYaw;
        }
        return original;
    }
}
