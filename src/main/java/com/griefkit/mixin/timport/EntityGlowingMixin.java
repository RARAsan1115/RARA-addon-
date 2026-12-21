/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.griefkit.mixin.timport;

import com.griefkit.utils.GlowingRegistry;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Entity.class})
public class EntityGlowingMixin {
    @Inject(method={"isGlowing"}, at={@At(value="HEAD")}, cancellable=true)
    private void mobanom_forceGlowing(CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity)(Object)this;
        if (GlowingRegistry.isGlowing(self.getId())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method={"getTeamColorValue"}, at={@At(value="HEAD")}, cancellable=true)
    private void mobanom_overrideGlowColor(CallbackInfoReturnable<Integer> cir) {
        Entity self = (Entity)(Object)this;
        if (GlowingRegistry.isGlowing(self.getId())) {
            int argb = GlowingRegistry.getColor(self.getId());
            cir.setReturnValue(argb & 0xFFFFFF);
        }
    }
}

