package com.hunterbuddy.modules.mixin;

import com.hunterbuddy.modules.AutoFlyingRegear;
import com.hunterbuddy.modules.ElytraRecast;
import com.hunterbuddy.modules.regear.util.RotationUtils;
import com.hunterbuddy.util.CachedModule;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.Brain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow
    private int jumpingCooldown;

    @Shadow
    public abstract Brain<?> getBrain();

    @Inject(at = @At("HEAD"), method = "tickMovement")
    private void hunterBuddy$clearJumpCooldown(CallbackInfo ci) {
        if (hunterBuddy$isLocalPlayer() && hunterBuddy$cooldownBlocked()) {
            this.jumpingCooldown = 0;
        }
    }

    @WrapOperation(
        method = "calcGlidingVelocity(Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getPitch()F")
    )
    private float hunterBuddy$sustainedPitch(LivingEntity entity, Operation<Float> original) {
        if (entity != MeteorClient.mc.player) return original.call(entity);
        Float pitch = RotationUtils.getInstance().getMovementPitch();
        return pitch != null ? pitch : original.call(entity);
    }

    @Unique
    private boolean hunterBuddy$isLocalPlayer() {
        return MeteorClient.mc.player != null && MeteorClient.mc.player.getBrain().equals(this.getBrain());
    }

    @Unique
    private boolean hunterBuddy$cooldownBlocked() {
        ElytraRecast recast = Modules.get().get(ElytraRecast.class);
        AutoFlyingRegear regear = Modules.get().get(AutoFlyingRegear.class);
        return (recast != null && recast.isRecovering())
            || (regear != null && regear.isTakingOff());
    }
}
