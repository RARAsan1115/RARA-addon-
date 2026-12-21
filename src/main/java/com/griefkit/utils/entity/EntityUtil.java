package com.griefkit.utils.entity;

import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.util.Hand;

import static meteordevelopment.meteorclient.MeteorClient.mc;

/**
 * Swing helpers matching LeavesHack's default GlobalSetting values:
 * attack/place swing = Packet, hand mode = MainHand.
 *
 * <p>Only the explicit HandSwingC2SPacket is sent. Calling
 * {@code mc.player.swingHand(hand)} as well would send a second packet because
 * ClientPlayerEntity#swingHand already transmits one.</p>
 */
public class EntityUtil {
    public static void attackSwingHand() {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }

    public static void placeSwingHand() {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
    }
}
