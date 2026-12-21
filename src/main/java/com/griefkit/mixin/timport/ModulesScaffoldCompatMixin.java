package com.griefkit.mixin.timport;

import com.griefkit.modules.Groundwork;
import com.griefkit.modules.GroundworkScaffoldCompat;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.movement.Scaffold;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Groundwork replaces Meteor's built-in Scaffold under the same module name,
 * which removes the built-in instance from {@code Modules.moduleInstances}.
 * Meteor's own player mixins still look up {@code Scaffold.class} directly, so
 * hand them the inert compatibility stand-in once Groundwork is registered.
 */
@Mixin(Modules.class)
public abstract class ModulesScaffoldCompatMixin {
    @Inject(
        method = "get(Ljava/lang/Class;)Lmeteordevelopment/meteorclient/systems/modules/Module;",
        at = @At("HEAD"),
        cancellable = true
    )
    @SuppressWarnings("unchecked")
    private <T extends Module> void rara$provideScaffoldCompat(Class<T> klass, CallbackInfoReturnable<T> cir) {
        if (klass == Scaffold.class && ((Modules) (Object) this).get(Groundwork.class) != null) {
            cir.setReturnValue((T) GroundworkScaffoldCompat.INSTANCE);
        }
    }
}
