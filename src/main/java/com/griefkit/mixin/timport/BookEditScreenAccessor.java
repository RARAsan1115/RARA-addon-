/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.screen.ingame.BookEditScreen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.griefkit.mixin.timport;

import java.util.List;
import net.minecraft.client.gui.screen.ingame.BookEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={BookEditScreen.class})
public interface BookEditScreenAccessor {
    @Accessor(value="pages")
    public List<String> rara$getPages();

    @Accessor(value="currentPage")
    public void rara$setCurrentPage(int var1);
}

