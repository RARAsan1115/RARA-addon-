package com.griefkit.utils.entity;

import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.util.Hand;

import static meteordevelopment.meteorclient.MeteorClient.mc;

public class EntityUtil {
    public static void attackSwingHand() {
        if (mc.player == null) return;
        Hand hand = Hand.MAIN_HAND;
        mc.player.swingHand(hand);
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
        }
    }

    public static void placeSwingHand() {
        if (mc.player == null) return;
        Hand hand = Hand.MAIN_HAND;
        mc.player.swingHand(hand);
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
        }
    }
}
