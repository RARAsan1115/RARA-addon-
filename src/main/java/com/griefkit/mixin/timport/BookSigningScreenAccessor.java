/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.screen.ingame.BookSigningScreen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.griefkit.mixin.timport;

import net.minecraft.client.gui.screen.ingame.BookSigningScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={BookSigningScreen.class})
public interface BookSigningScreenAccessor {
    @Accessor(value="bookTitle")
    public void rara$setBookTitle(String var1);
}

