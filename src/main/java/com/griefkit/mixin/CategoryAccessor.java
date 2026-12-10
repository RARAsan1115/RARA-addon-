package com.griefkit.mixin;

import meteordevelopment.meteorclient.systems.modules.Category;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Lets the addon replace the (final) icon of its own categories.
 *
 * <p>Meteor only offers a constructor that takes the icon, so changing it at
 * runtime needs an accessor. This is the same approach Stardust uses for its
 * Themed Category Icons feature.</p>
 */
@Mixin(value = Category.class, remap = false)
public interface CategoryAccessor {
    @Mutable
    @Accessor("icon")
    void griefkit$setIcon(ItemStack icon);
}
