package com.griefkit.mixin.jjs;

import com.griefkit.modules.RareItemHighlighter;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Rare Item Highlighter (ported from JJ's Tools), drawn as the slot background before the item. */
@Mixin(HandledScreen.class)
public abstract class HandledScreenRareItemMixin {
    @Inject(method = "drawSlot", at = @At("HEAD"))
    private void rara$rareItemBackground(DrawContext context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        Modules modules = Modules.get();
        if (modules == null) return;

        RareItemHighlighter finder = modules.get(RareItemHighlighter.class);
        if (finder == null || !finder.isActive() || !finder.shouldHighlightSlot(slot.getStack())) return;

        context.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, finder.color.get().getPacked());
    }
}
