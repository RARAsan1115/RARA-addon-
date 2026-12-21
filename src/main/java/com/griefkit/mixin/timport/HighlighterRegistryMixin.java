/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  xaero.map.highlight.AbstractHighlighter
 *  xaero.map.highlight.HighlighterRegistry
 */
package com.griefkit.mixin.timport;

import com.griefkit.hud.SkipperHud;
import com.griefkit.modules.PortalSkipFinder;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.map.highlight.AbstractHighlighter;
import xaero.map.highlight.HighlighterRegistry;

@Pseudo
@Mixin(value={HighlighterRegistry.class}, remap=false)
public abstract class HighlighterRegistryMixin {
    @Shadow(remap=false)
    public abstract void register(AbstractHighlighter var1);

    @Inject(method={"<init>"}, at={@At(value="TAIL")}, require=0, remap=false)
    private void onInit(CallbackInfo ci) {
        this.register((AbstractHighlighter)new SkipperHud((cx, cz) -> {
            PortalSkipFinder skipper = (PortalSkipFinder)Modules.get().get(PortalSkipFinder.class);
            return skipper != null && skipper.isActive() ? skipper.getXaeroColor((int)cx, (int)cz) : 0;
        }));
    }
}

