package com.griefkit.mixin;

//? if >=1.21.6 {
import net.minecraft.util.PlayerInput;
//?}
import com.griefkit.events.KeyboardInputEvent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Posts KeyboardInputEvent so MoveFixUtil can rotate movement input against
 * the silent target yaw. 1.21.6+ exposes PlayerInput; 1.21.1 uses the legacy
 * movement fields directly.
 */
@Mixin(KeyboardInput.class)
public class RotationKeyboardInputMixin {
    //? if >=1.21.6 {
    @ModifyExpressionValue(method = "tick", at = @At(value = "NEW", target = "(ZZZZZZZ)Lnet/minecraft/util/PlayerInput;"))
    private PlayerInput griefkit$redirectKeyPresses(PlayerInput original) {
        KeyboardInputEvent event = new KeyboardInputEvent(original.forward(), original.backward(), original.left(), original.right(), original.jump(), original.sneak(), original.sprint());
        return MeteorClient.EVENT_BUS.post(event).toNewInput();
    }
    //?} else {
    /*@Inject(method = "tick", at = @At("TAIL"))
    private void griefkit$redirectKeyPressesLegacy(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        KeyboardInput self = (KeyboardInput) (Object) this;
        KeyboardInputEvent event = new KeyboardInputEvent(self.pressingForward, self.pressingBack, self.pressingLeft, self.pressingRight, self.jumping, self.sneaking, false);
        MeteorClient.EVENT_BUS.post(event);

        float forward = event.getForward();
        float strafe = event.getStrafe();
        float scale = slowDown ? slowDownFactor : 1.0F;

        self.pressingForward = forward > 0.0F;
        self.pressingBack = forward < 0.0F;
        self.pressingLeft = strafe > 0.0F;
        self.pressingRight = strafe < 0.0F;
        self.movementForward = forward * scale;
        self.movementSideways = strafe * scale;
    }
    *///?}
}
