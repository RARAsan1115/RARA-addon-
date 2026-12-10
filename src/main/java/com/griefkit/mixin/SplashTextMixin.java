package com.griefkit.mixin;

import com.griefkit.modules.TitleScreenTweaks;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ported from Stardust's SplashTextRendererMixin.
 *
 * <p>1.21.1 draws the splash text with a string and an ARGB colour, while
 * 1.21.11 uses the new text consumer. Each branch uses the appropriate API.</p>
 */
@Mixin(SplashTextRenderer.class)
public class SplashTextMixin {
    //? if >=1.21.11 {
    @Shadow
    @Final
    @Mutable
    private Text text;

    @Unique
    private Text griefkit$originalText;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void griefkit$captureText(Text text, CallbackInfo ci) {
        this.griefkit$originalText = text;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void griefkit$colorText(DrawContext context, int width, TextRenderer textRenderer, float alpha, CallbackInfo ci) {
        if (griefkit$originalText == null) return;

        TitleScreenTweaks tweaks = TitleScreenTweaks.INSTANCE;
        if (tweaks != null && tweaks.greenSplashText()) {
            this.text = griefkit$originalText.copy()
                .setStyle(griefkit$originalText.getStyle().withColor(0x54FB54));
        } else {
            this.text = griefkit$originalText;
        }
    }
    //?} else {
    @ModifyArg(
        method = "render",
        require = 0,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawCenteredTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;III)V"
        ),
        index = 4
    )
    private int griefkit$colorText(int color) {
        TitleScreenTweaks tweaks = TitleScreenTweaks.INSTANCE;
        return (tweaks != null && tweaks.greenSplashText()) ? 0x54FB54 : color;
    }
    //?}
}
