package com.griefkit.utils;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 1.21.1 〜 1.21.11 のマルチバージョン両対応のための互換性ユーティリティ
 */
public final class CompatUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private static Field selectedSlotField = null;
    private static Method explosionGetXMethod = null;
    private static Method explosionGetYMethod = null;
    private static Method explosionGetZMethod = null;
    private static Method registryGet1211Method = null;

    static {
        // 1.21.1 PlayerInventory.selectedSlot (intermediary: field_7545, yarn: selectedSlot)
        for (String name : new String[]{"field_7545", "selectedSlot"}) {
            try {
                selectedSlotField = PlayerInventory.class.getDeclaredField(name);
                selectedSlotField.setAccessible(true);
                break;
            } catch (Throwable ignored) {}
        }

        // 1.21.1 ExplosionS2CPacket getX/getY/getZ (intermediary: method_11475, method_11477, method_11478)
        for (String[] names : new String[][]{
            {"method_11475", "method_11477", "method_11478"},
            {"getX", "getY", "getZ"}
        }) {
            try {
                explosionGetXMethod = ExplosionS2CPacket.class.getMethod(names[0]);
                explosionGetYMethod = ExplosionS2CPacket.class.getMethod(names[1]);
                explosionGetZMethod = ExplosionS2CPacket.class.getMethod(names[2]);
                break;
            } catch (Throwable ignored) {}
        }

        // 1.21.1 Registry.get(Identifier) (intermediary: method_10223, yarn: get)
        for (String name : new String[]{"method_10223", "get"}) {
            try {
                registryGet1211Method = Registries.ITEM.getClass().getMethod(name, Identifier.class);
                break;
            } catch (Throwable ignored) {}
        }
        if (registryGet1211Method == null) {
            try {
                for (Method m : Registries.ITEM.getClass().getMethods()) {
                    if (m.getParameterCount() == 1
                        && m.getParameterTypes()[0] == Identifier.class
                        && m.getReturnType() == Object.class) {
                        registryGet1211Method = m;
                        break;
                    }
                }
            } catch (Throwable ignored) {}
        }
    }

    public static int getSelectedSlot(PlayerInventory inv) {
        if (inv == null) return 0;
        try {
            return inv.getSelectedSlot();
        } catch (NoSuchMethodError | AbstractMethodError ignored) {}
        if (selectedSlotField != null) {
            try {
                return selectedSlotField.getInt(inv);
            } catch (Throwable ignored) {}
        }
        return 0;
    }

    public static void setSelectedSlot(PlayerInventory inv, int slot) {
        if (inv == null) return;
        try {
            inv.setSelectedSlot(slot);
            return;
        } catch (NoSuchMethodError | AbstractMethodError ignored) {}
        if (selectedSlotField != null) {
            try {
                selectedSlotField.setInt(inv, slot);
            } catch (Throwable ignored) {}
        }
    }

    public static Vec3d getEntityPos(Entity entity) {
        if (entity == null) return Vec3d.ZERO;
        return new Vec3d(entity.getX(), entity.getY(), entity.getZ());
    }

    public static Vec3d getExplosionPos(ExplosionS2CPacket packet) {
        if (packet == null) return Vec3d.ZERO;
        try {
            return packet.center();
        } catch (NoSuchMethodError | AbstractMethodError ignored) {}
        if (explosionGetXMethod != null && explosionGetYMethod != null && explosionGetZMethod != null) {
            try {
                double x = (double) explosionGetXMethod.invoke(packet);
                double y = (double) explosionGetYMethod.invoke(packet);
                double z = (double) explosionGetZMethod.invoke(packet);
                return new Vec3d(x, y, z);
            } catch (Throwable ignored) {}
        }
        return Vec3d.ZERO;
    }

    /**
     * BlockStateからfacingプロパティのDirectionを安全に取得（1.21.1 / 1.21.11 両対応）
     */
    public static Direction getFacing(BlockState state) {
        if (state == null) return Direction.NORTH;
        for (Property<?> prop : state.getProperties()) {
            if ("facing".equals(prop.getName())) {
                Object val = state.get(prop);
                if (val instanceof Direction dir) {
                    return dir;
                }
            }
        }
        return Direction.NORTH;
    }

    /**
     * アイテムのIDを文字列として取得（1.21.1 / 1.21.11 両対応）
     */
    public static String getItemId(Item item) {
        if (item == null) return "minecraft:air";
        try {
            Identifier id = Registries.ITEM.getId(item);
            if (id != null) return id.toString();
        } catch (Throwable ignored) {}
        return "minecraft:air";
    }

    /**
     * 文字列IDからItemを取得（1.21.1 / 1.21.11 両対応）
     */
    public static Item getItemByIdentifier(String id) {
        if (id == null || id.isEmpty()) return Items.AIR;
        try {
            Identifier identifier = Identifier.of(id);
            try {
                Item itm = Registries.ITEM.get(identifier);
                if (itm != null) return itm;
            } catch (NoSuchMethodError | AbstractMethodError ignored) {}

            if (registryGet1211Method != null) {
                Object result = registryGet1211Method.invoke(Registries.ITEM, identifier);
                if (result instanceof Item itm) return itm;
            }
        } catch (Throwable ignored) {}
        return Items.AIR;
    }
}
