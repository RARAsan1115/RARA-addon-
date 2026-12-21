package com.griefkit.mixin;

import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerInteractItemC2SPacket.class)
public interface PlayerInteractItemC2SPacketAccessor {
    @Mutable
    @Accessor("yaw")
    void griefkit$setYaw(float yaw);

    @Mutable
    @Accessor("pitch")
    void griefkit$setPitch(float pitch);
}
