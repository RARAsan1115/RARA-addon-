package com.hunterbuddy.modules.mixin.render;

import com.griefkit.mixin.ElytraEntityModelAccessor;
import com.griefkit.utils.WingTipTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import net.minecraft.client.render.entity.model.ElytraEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ported from HunterBuddy's {@code ElytraWingTipCaptureMixin} (1.21.11 deferred model rendering path).
 *
 * <p>Reads the exact world position of the elytra's two wingtips at the one point they are actually drawn:
 * inside {@link ModelCommandRenderer}'s per-command {@code render}, right after {@code setAngles}, while the
 * shared wing {@link ModelPart}s hold this command's pose. The computed positions are left in
 * {@link WingTipTracker} for FlightTrail.</p>
 */
@Mixin(ModelCommandRenderer.class)
public abstract class ElytraWingTipCaptureMixin {
    /** Generous on purpose: only needs to rule out a stranger standing yards away, not pin the exact tick. */
    private static final double POSITION_MATCH_RADIUS_SQ = 9.0;
    private static final double WING_TIP_RADIUS_SQ = 9.0;

    @Inject(
        method = "render(Lnet/minecraft/client/render/command/OrderedRenderCommandQueueImpl$ModelCommand;Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/client/render/OutlineVertexConsumerProvider;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;)V",
        // Not HEAD: at HEAD, model2.setAngles(model.state()) has not run yet, so the shared wing ModelParts
        // still hold whatever pose the previous setAngles+render call left in them. Landing right after this
        // exact call is what makes the angles this reads actually this command's.
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/model/Model;setAngles(Ljava/lang/Object;)V",
            shift = At.Shift.AFTER
        )
    )
    private <S> void hb$captureWingTips(
        OrderedRenderCommandQueueImpl.ModelCommand<S> command, RenderLayer renderLayer, VertexConsumer vertexConsumer,
        OutlineVertexConsumerProvider outlineVertexConsumers, VertexConsumerProvider.Immediate crumblingOverlayVertexConsumers, CallbackInfo ci
    ) {
        if (!(command.model() instanceof ElytraEntityModel elytraModel)) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        S state = command.state();
        if (mc.player == null || !(state instanceof BipedEntityRenderState bipedState)) return;

        // The render state carries no id to compare directly; either signal matching is treated as enough.
        boolean nameMatches = state instanceof PlayerEntityRenderState playerState
            && playerState.playerName != null
            && playerState.playerName.getString().equals(mc.player.getGameProfile().name());
        double dx = bipedState.x - mc.player.getX();
        double dy = bipedState.y - mc.player.getY();
        double dz = bipedState.z - mc.player.getZ();
        boolean positionMatches = dx * dx + dy * dy + dz * dz < POSITION_MATCH_RADIUS_SQ;
        if (!nameMatches && !positionMatches) return;

        ElytraEntityModelAccessor accessor = (ElytraEntityModelAccessor) (Object) elytraModel;
        long now = System.currentTimeMillis();

        MatrixStack matrices = new MatrixStack();
        matrices.push();
        matrices.peek().copy(command.matricesEntry());
        Vec3d left = hb$captureWing(matrices, accessor.getLeftWing(), WingTipTracker.LEFT_LOCAL_TIP);
        Vec3d right = hb$captureWing(matrices, accessor.getRightWing(), WingTipTracker.RIGHT_LOCAL_TIP);
        matrices.pop();

        Vec3d origin = new Vec3d(bipedState.x, bipedState.y, bipedState.z);
        if (left.squaredDistanceTo(origin) > WING_TIP_RADIUS_SQ || right.squaredDistanceTo(origin) > WING_TIP_RADIUS_SQ) return;

        WingTipTracker.captureLeft(left, now);
        WingTipTracker.captureRight(right, now);

        if (state instanceof PlayerEntityRenderState glidingState && glidingState.isGliding) {
            float glideAngle = WingTipTracker.glideAngle(glidingState.getGlidingProgress(), glidingState.pitch);
            WingTipTracker.captureBody(
                WingTipTracker.toBody(left.subtract(origin), glidingState.bodyYaw, glideAngle),
                WingTipTracker.toBody(right.subtract(origin), glidingState.bodyYaw, glideAngle)
            );
        } else {
            WingTipTracker.captureBody(null, null);
        }
    }

    private static Vec3d hb$captureWing(MatrixStack matrices, ModelPart wing, Vec3d local) {
        matrices.push();
        // The same real transform the wing itself is about to render with: pivot, then the pitch/roll/yaw the
        // game already computed for this exact frame.
        wing.applyTransform(matrices);
        Matrix4f positionMatrix = matrices.peek().getPositionMatrix();

        Vector4f point = new Vector4f((float) local.x, (float) local.y, (float) local.z, 1.0F);
        point.mul(positionMatrix);

        // Entity rendering is camera-relative for float precision at large coordinates; adding the camera's
        // own world position back turns this into an absolute position FlightTrail can use directly.
        Vec3d cameraPos = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
        Vec3d world = new Vec3d(point.x() + cameraPos.x, point.y() + cameraPos.y, point.z() + cameraPos.z);

        matrices.pop();
        return world;
    }
}
