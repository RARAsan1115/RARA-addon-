package com.griefkit.mixin;

import com.griefkit.modules.TitleScreenTweaks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ported from Stardust's TitleScreenMixin.
 *
 * <p>Adds the optional 2b2t direct connect button and rotates the splash text.
 * Green splash text is handled by {@link SplashTextMixin} because the render
 * signature differs between 1.21.1 and 1.21.11.</p>
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    @Unique
    private static final ServerInfo GRIEFKIT_2B2T =
        new ServerInfo("2b2t", "2b2t.org", ServerInfo.ServerType.OTHER);

    @Shadow
    private @Nullable SplashTextRenderer splashText;

    @Unique
    private int griefkit$timer = 0;

    @Unique
    private @Nullable MinecraftClient griefkit$mc = null;

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Unique
    private void griefkit$onClick2b2t(ButtonWidget button) {
        if (griefkit$mc == null) griefkit$mc = MinecraftClient.getInstance();

        ConnectScreen.connect(
            griefkit$mc.currentScreen,
            griefkit$mc,
            ServerAddress.parse(GRIEFKIT_2B2T.address),
            GRIEFKIT_2B2T,
            true,
            null
        );
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void griefkit$init(CallbackInfo ci) {
        TitleScreenTweaks tweaks = TitleScreenTweaks.INSTANCE;
        if (tweaks == null || !tweaks.directConnectButton()) return;

        addDrawableChild(ButtonWidget.builder(Text.of("§c§l2§a§lB"), this::griefkit$onClick2b2t)
            .dimensions(width / 2 + 104, height / 4 + 72, 20, 20)
            .build()
        );
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void griefkit$tick(CallbackInfo ci) {
        if (griefkit$mc == null) {
            griefkit$mc = MinecraftClient.getInstance();
            return;
        }

        ++griefkit$timer;

        TitleScreenTweaks tweaks = TitleScreenTweaks.INSTANCE;
        if (griefkit$timer >= 420 && tweaks != null && tweaks.rotateSplashText()) {
            griefkit$timer = 0;
            splashText = griefkit$mc.getSplashTextLoader().get();
        }
    }
}
