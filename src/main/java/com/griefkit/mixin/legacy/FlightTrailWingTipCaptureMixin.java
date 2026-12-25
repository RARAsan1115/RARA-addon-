package com.griefkit.mixin.legacy;

import com.griefkit.mixin.ElytraEntityModelAccessor;
import com.griefkit.utils.WingTipTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ElytraFeatureRenderer;
import net.minecraft.client.render.entity.model.ElytraEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.21.1 counterpart of HunterBuddy's {@code ElytraWingTipCaptureMixin}: 1.21.1 renders the elytra
 * immediately inside {@link ElytraFeatureRenderer#render}, so the exact wingtip world positions are read
 * right after the elytra model has been posed for this frame.
 */
@Mixin(ElytraFeatureRenderer.class)
public abstract class FlightTrailWingTipCaptureMixin {
    private static final double WING_TIP_RADIUS_SQ = 9.0;

    @Shadow @Final private ElytraEntityModel<?> elytra;

    @Inject(
        method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/model/ElytraEntityModel;setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V",
            shift = At.Shift.AFTER
        )
    )
    private void rara$captureWingTips(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, LivingEntity entity,
        float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch, CallbackInfo ci
    ) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || entity != mc.player) return;

        ElytraEntityModelAccessor accessor = (ElytraEntityModelAccessor) (Object) this.elytra;
        long now = System.currentTimeMillis();

        Vec3d left = rara$captureWing(matrices, accessor.getLeftWing(), WingTipTracker.LEFT_LOCAL_TIP, mc);
        Vec3d right = rara$captureWing(matrices, accessor.getRightWing(), WingTipTracker.RIGHT_LOCAL_TIP, mc);

        Vec3d origin = mc.player.getLerpedPos(tickDelta);
        if (left.squaredDistanceTo(origin) > WING_TIP_RADIUS_SQ || right.squaredDistanceTo(origin) > WING_TIP_RADIUS_SQ) return;

        WingTipTracker.captureLeft(left, now);
        WingTipTracker.captureRight(right, now);

        if (mc.player.isFallFlying()) {
            float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, mc.player.prevBodyYaw, mc.player.bodyYaw);
            float glideAngle = WingTipTracker.glideAngle(
                WingTipTracker.glidingProgress(mc.player.getFallFlyingTicks() + tickDelta),
                mc.player.getPitch(tickDelta)
            );
            WingTipTracker.captureBody(
                WingTipTracker.toBody(left.subtract(origin), bodyYaw, glideAngle),
                WingTipTracker.toBody(right.subtract(origin), bodyYaw, glideAngle)
            );
        } else {
            WingTipTracker.captureBody(null, null);
        }
    }

    private static Vec3d rara$captureWing(MatrixStack matrices, ModelPart wing, Vec3d local, MinecraftClient mc) {
        matrices.push();
        try {
            // Same transform the wing is rendered with: pivot translate + pitch/yaw/roll (+ scale).
            wing.rotate(matrices);
            Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
            Vector3f point = positionMatrix.transformPosition(new Vector3f((float) local.x, (float) local.y, (float) local.z));

            // Entity rendering is camera-relative; add the camera's own world position back.
            Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
            return new Vec3d(point.x + cameraPos.x, point.y + cameraPos.y, point.z + cameraPos.z);
        } finally {
            matrices.pop();
        }
    }
}
