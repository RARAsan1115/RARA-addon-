package com.griefkit.modules;

import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.ItemListSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Graveyard extends Module {
    private static final long XP_NOTIFY_COOLDOWN_MS = 3_000L;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgEnchantment = settings.createGroup("Enchantment Filter");

    private final Setting<Integer> range = sgGeneral.add(new IntSetting.Builder()
        .name("range")
        .description("Detection range in blocks.")
        .defaultValue(32)
        .range(16, 256)
        .sliderRange(16, 256)
        .build()
    );

    private final Setting<Boolean> showBeam = sgGeneral.add(new BoolSetting.Builder()
        .name("show-beam")
        .description("Show beams above found items and XP orbs.")
        .defaultValue(true)
        .build()
    );

    private final Setting<SettingColor> beamColor = sgGeneral.add(new ColorSetting.Builder()
        .name("beam-color")
        .description("Color of item beams.")
        .defaultValue(new SettingColor(255, 255, 255, 200))
        .visible(showBeam::get)
        .build()
    );

    private final Setting<Double> beamWidth = sgGeneral.add(new DoubleSetting.Builder()
        .name("beam-width")
        .description("Beam thickness in blocks.")
        .defaultValue(0.15)
        .range(0.05, 0.5)
        .sliderRange(0.05, 0.5)
        .visible(showBeam::get)
        .build()
    );

    private final Setting<Boolean> onlyNearest = sgGeneral.add(new BoolSetting.Builder()
        .name("only-nearest")
        .description("Only highlight and notify about one matching item (closest when sorting by distance).")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> notification = sgGeneral.add(new BoolSetting.Builder()
        .name("notification")
        .description("Notify in chat and play a sound when matching items or XP orbs are found.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> sortByDistance = sgGeneral.add(new BoolSetting.Builder()
        .name("sort-by-distance")
        .description("Sort matching items by distance before selecting the nearest one.")
        .defaultValue(false)
        .build()
    );

    private final Setting<List<Item>> whitelistedItems = sgGeneral.add(new ItemListSetting.Builder()
        .name("whitelisted-items")
        .description("Items to detect on the ground.")
        .defaultValue(List.of(
            Items.ELYTRA, Items.TOTEM_OF_UNDYING, Items.BOW, Items.FLINT_AND_STEEL,
            Items.ENCHANTED_GOLDEN_APPLE, Items.FIREWORK_ROCKET,
            Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL,
            Items.DIAMOND_SWORD, Items.DIAMOND_HOE,
            Items.NETHERITE_PICKAXE, Items.NETHERITE_AXE, Items.NETHERITE_SHOVEL,
            Items.NETHERITE_SWORD, Items.NETHERITE_HOE,
            Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS,
            Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS,
            Items.SHULKER_BOX, Items.WHITE_SHULKER_BOX, Items.ORANGE_SHULKER_BOX, Items.MAGENTA_SHULKER_BOX,
            Items.LIGHT_BLUE_SHULKER_BOX, Items.YELLOW_SHULKER_BOX, Items.LIME_SHULKER_BOX, Items.PINK_SHULKER_BOX,
            Items.GRAY_SHULKER_BOX, Items.LIGHT_GRAY_SHULKER_BOX, Items.CYAN_SHULKER_BOX, Items.PURPLE_SHULKER_BOX,
            Items.BLUE_SHULKER_BOX, Items.BROWN_SHULKER_BOX, Items.GREEN_SHULKER_BOX, Items.RED_SHULKER_BOX,
            Items.BLACK_SHULKER_BOX
        ))
        .build()
    );

    private final Setting<Boolean> detectXpOrbs = sgGeneral.add(new BoolSetting.Builder()
        .name("detect-xp-orbs")
        .description("Detect XP orbs and notify when any are nearby.")
        .defaultValue(true)
        .build()
    );

    private final Setting<SettingColor> xpBeamColor = sgGeneral.add(new ColorSetting.Builder()
        .name("xp-beam-color")
        .description("Color of XP orb beams.")
        .defaultValue(new SettingColor(255, 255, 0, 200))
        .visible(() -> detectXpOrbs.get() && showBeam.get())
        .build()
    );

    private final Setting<Boolean> enchantedOnly = sgEnchantment.add(new BoolSetting.Builder()
        .name("enchanted-only")
        .description("Only detect enchanted whitelisted items that can be enchanted.")
        .defaultValue(false)
        .build()
    );

    private final Setting<SettingColor> enchantedBeamColor = sgEnchantment.add(new ColorSetting.Builder()
        .name("enchanted-beam-color")
        .description("Optional beam color for enchanted items.")
        .defaultValue(new SettingColor(180, 80, 255, 220))
        .visible(() -> !enchantedOnly.get() && showBeam.get())
        .build()
    );

    private final Setting<Boolean> separateEnchantedColor = sgEnchantment.add(new BoolSetting.Builder()
        .name("separate-enchanted-color")
        .description("Use a separate color for enchanted items.")
        .defaultValue(false)
        .visible(() -> !enchantedOnly.get() && showBeam.get())
        .build()
    );

    private final List<ItemEntity> itemsToRender = new ArrayList<>();
    private final List<ExperienceOrbEntity> xpOrbsToRender = new ArrayList<>();
    private final Set<Integer> notifiedItemEntities = new HashSet<>();
    private long lastXpNotifyTime;

    public Graveyard() {
        super(Categories.Render, "graveyard", "Highlights valuable dropped items and nearby XP orbs.");
    }

    @Override
    public void onActivate() {
        clearState();
    }

    @Override
    public void onDeactivate() {
        clearState();
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.world == null || mc.player == null) {
            clearState();
            return;
        }

        notifiedItemEntities.removeIf(id -> mc.world.getEntityById(id) == null);
        itemsToRender.clear();
        xpOrbsToRender.clear();

        Box searchArea = new Box(mc.player.getBlockPos()).expand(range.get());
        List<ItemEntity> matching = mc.world.getEntitiesByClass(ItemEntity.class, searchArea, entity -> {
            ItemStack stack = entity.getStack();
            if (!whitelistedItems.get().contains(stack.getItem())) return false;
            return !enchantedOnly.get() || !stack.isEnchantable() || isEnchanted(stack);
        });

        if (sortByDistance.get()) {
            matching.sort(Comparator.comparingDouble(mc.player::squaredDistanceTo));
        }

        if (onlyNearest.get() && !matching.isEmpty()) {
            ItemEntity selected = matching.get(0);
            itemsToRender.add(selected);
            notifyIfNew(selected);
        } else {
            itemsToRender.addAll(matching);
            for (ItemEntity item : matching) notifyIfNew(item);
        }

        if (detectXpOrbs.get()) {
            List<ExperienceOrbEntity> nearbyOrbs =
                mc.world.getEntitiesByClass(ExperienceOrbEntity.class, searchArea, entity -> true);
            xpOrbsToRender.addAll(nearbyOrbs);

            long now = System.currentTimeMillis();
            if (notification.get() && !nearbyOrbs.isEmpty() && now - lastXpNotifyTime >= XP_NOTIFY_COOLDOWN_MS) {
                lastXpNotifyTime = now;
                info("Found XP orbs nearby!");
                mc.player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.8f, 1.5f);
            }
        }
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        if (mc.world == null || !showBeam.get()) return;

        double halfWidth = beamWidth.get() / 2.0;
        double topOfWorld = mc.world.getHeight();
        boolean useSeparateColor = separateEnchantedColor.get() && !enchantedOnly.get();

        for (ItemEntity item : itemsToRender) {
            SettingColor color = useSeparateColor && isEnchanted(item.getStack())
                ? enchantedBeamColor.get()
                : beamColor.get();
            drawBeam(event, new Vec3d(item.getX(), item.getY(), item.getZ()), halfWidth, topOfWorld, color);
        }

        for (ExperienceOrbEntity orb : xpOrbsToRender) {
            drawBeam(event, new Vec3d(orb.getX(), orb.getY(), orb.getZ()), halfWidth, topOfWorld, xpBeamColor.get());
        }
    }

    private void drawBeam(Render3DEvent event, Vec3d position, double halfWidth, double topOfWorld, SettingColor color) {
        Box beam = new Box(
            position.x - halfWidth, position.y, position.z - halfWidth,
            position.x + halfWidth, topOfWorld, position.z + halfWidth
        );
        event.renderer.box(beam, color, color, ShapeMode.Both, 0);
    }

    private boolean isEnchanted(ItemStack stack) {
        return !stack.getOrDefault(DataComponentTypes.ENCHANTMENTS, net.minecraft.component.type.ItemEnchantmentsComponent.DEFAULT).isEmpty()
            || !stack.getOrDefault(DataComponentTypes.STORED_ENCHANTMENTS, net.minecraft.component.type.ItemEnchantmentsComponent.DEFAULT).isEmpty();
    }

    private void notifyIfNew(ItemEntity item) {
        if (!notifiedItemEntities.add(item.getId()) || !notification.get()) return;
        info("Found: %s", item.getStack().getName().getString());
        mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.0f);
    }

    private void clearState() {
        notifiedItemEntities.clear();
        itemsToRender.clear();
        xpOrbsToRender.clear();
        lastXpNotifyTime = 0;
    }
}
