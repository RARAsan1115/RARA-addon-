/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.BookEditScreen
 *  net.minecraft.client.gui.screen.ingame.BookSigningScreen
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.Hand
 */
package com.griefkit.modules;

import com.griefkit.mixin.timport.BookEditScreenAccessor;
import com.griefkit.mixin.timport.BookEditScreenModernAccessor;
import com.griefkit.mixin.timport.BookSigningScreenAccessor;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import net.minecraft.client.gui.screen.ingame.BookSigningScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;

public final class ManuscriptScreenCompat {
    private ManuscriptScreenCompat() {
    }

    public static boolean isBookWorkflowScreen(Screen screen) {
        return screen instanceof BookEditScreen || screen instanceof BookSigningScreen;
    }

    public static void update(BookEditScreen screen, List<String> pages, boolean sign, String title, Hand hand) {
        BookEditScreenAccessor pageAccessor = (BookEditScreenAccessor)screen;
        pageAccessor.rara$getPages().clear();
        pageAccessor.rara$getPages().addAll(pages);
        pageAccessor.rara$setCurrentPage(pages.size() - 1);
        ((BookEditScreenModernAccessor)screen).rara$updatePage();
        if (sign) {
            BookSigningScreen signingScreen = new BookSigningScreen(screen, (PlayerEntity)MinecraftClient.getInstance().player, hand, pages);
            ((BookSigningScreenAccessor)signingScreen).rara$setBookTitle(title);
            MinecraftClient.getInstance().setScreen((Screen)signingScreen);
        }
    }
}

