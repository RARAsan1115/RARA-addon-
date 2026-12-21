/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.WorldRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.griefkit.mixin.timport;

import com.griefkit.utils.GlowingRegistry;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={WorldRenderer.class})
public class EntityGlowingColorMixin {
    @Inject(method={"canDrawEntityOutlines"}, at={@At(value="HEAD")}, cancellable=true)
    private void forceEntityOutlines(CallbackInfoReturnable<Boolean> cir) {
        if (!GlowingRegistry.isEmpty()) {
            cir.setReturnValue(true);
        }
    }
}

