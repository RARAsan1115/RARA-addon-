package com.griefkit.mixin;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.ElytraEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the two wing parts of the vanilla elytra model so the wingtip capture mixins (one per Minecraft
 * version) can read the real rendered wingtip world positions for FlightTrail.
 */
@Mixin(ElytraEntityModel.class)
public interface ElytraEntityModelAccessor {
    @Accessor("leftWing")
    ModelPart getLeftWing();

    @Accessor("rightWing")
    ModelPart getRightWing();
}
