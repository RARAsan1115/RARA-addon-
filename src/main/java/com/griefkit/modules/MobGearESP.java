package com.griefkit.modules;

import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnchantmentListSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.ItemListSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.entity.EntityUtils;
import meteordevelopment.meteorclient.utils.player.PlayerUtils;
import meteordevelopment.meteorclient.utils.render.RenderUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MobGearESP extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgColors = settings.createGroup("Colors");

    private final Setting<ShapeMode> shapeMode = sgGeneral.add(new EnumSetting.Builder<ShapeMode>()
        .name("shape-mode")
        .description("How the entity boxes are rendered.")
        .defaultValue(ShapeMode.Both)
        .build()
    );

    private final Setting<Double> fillOpacity = sgGeneral.add(new DoubleSetting.Builder()
        .name("fill-opacity")
        .description("Opacity of the box fill.")
        .defaultValue(0.3)
        .range(0, 1)
        .sliderRange(0, 1)
        .build()
    );

    private final Setting<Double> fadeDistance = sgGeneral.add(new DoubleSetting.Builder()
        .name("fade-distance")
        .description("Distance from the camera where entity box and tracer colors fade in.")
        .defaultValue(3)
        .range(0, 12)
        .sliderRange(0, 12)
        .build()
    );

    private final Setting<List<Item>> items = sgGeneral.add(new ItemListSetting.Builder()
        .name("item-checker")
        .description("Player-like items to detect on mobs.")
        .defaultValue(defaultPlayerItems())
        .build()
    );

    private final Setting<Boolean> enchants = sgGeneral.add(new BoolSetting.Builder()
        .name("enforce-item-enchants")
        .description("Requires armor and tools to be enchanted.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> certainEnchants = sgGeneral.add(new BoolSetting.Builder()
        .name("find-certain-item-enchants")
        .description("Requires configured enchantments on recognized gear.")
        .defaultValue(false)
        .visible(enchants::get)
        .build()
    );

    private final Setting<Set<RegistryKey<Enchantment>>> toolEnchants = sgGeneral.add(new EnchantmentListSetting.Builder()
        .name("mining-tool-enchants")
        .description("Required enchantments for mining tools.")
        .defaultValue(Enchantments.EFFICIENCY, Enchantments.UNBREAKING, Enchantments.MENDING)
        .visible(() -> enchants.get() && certainEnchants.get())
        .build()
    );

    private final Setting<Set<RegistryKey<Enchantment>>> swordEnchants = sgGeneral.add(new EnchantmentListSetting.Builder()
        .name("sword-enchants")
        .description("Required enchantments for swords.")
        .defaultValue(Enchantments.UNBREAKING, Enchantments.MENDING)
        .visible(() -> enchants.get() && certainEnchants.get())
        .build()
    );

    private final Setting<Set<RegistryKey<Enchantment>>> armorEnchants = sgGeneral.add(new EnchantmentListSetting.Builder()
        .name("armor-enchants")
        .description("Required enchantments for armor.")
        .defaultValue(Enchantments.UNBREAKING, Enchantments.MENDING)
        .visible(() -> enchants.get() && certainEnchants.get())
        .build()
    );

    private final Setting<Set<RegistryKey<Enchantment>>> maceEnchants = sgGeneral.add(new EnchantmentListSetting.Builder()
        .name("mace-enchants")
        .description("Required enchantments for maces.")
        .defaultValue(Enchantments.UNBREAKING, Enchantments.MENDING)
        .visible(() -> enchants.get() && certainEnchants.get())
        .build()
    );

    private final Setting<Set<RegistryKey<Enchantment>>> tridentEnchants = sgGeneral.add(new EnchantmentListSetting.Builder()
        .name("trident-enchants")
        .description("Required enchantments for tridents.")
        .defaultValue(Enchantments.UNBREAKING, Enchantments.MENDING)
        .visible(() -> enchants.get() && certainEnchants.get())
        .build()
    );

    private final Setting<Boolean> chatFeedback = sgGeneral.add(new BoolSetting.Builder()
        .name("chat-feedback")
        .description("Announce newly detected mobs in chat.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> coordsInChat = sgGeneral.add(new BoolSetting.Builder()
        .name("display-coords-in-chat")
        .description("Include coordinates in detection messages.")
        .defaultValue(true)
        .visible(chatFeedback::get)
        .build()
    );

    private final Setting<Boolean> itemsInChat = sgGeneral.add(new BoolSetting.Builder()
        .name("display-found-items-in-chat")
        .description("Include matching equipment in detection messages.")
        .defaultValue(true)
        .visible(chatFeedback::get)
        .build()
    );

    private final Setting<Boolean> tracers = sgGeneral.add(new BoolSetting.Builder()
        .name("tracers")
        .description("Draw tracers to detected mobs.")
        .defaultValue(true)
        .build()
    );

    private final Setting<SettingColor> monstersColor = sgColors.add(new ColorSetting.Builder()
        .name("monsters-color")
        .description("Bounding box and tracer color for detected mobs.")
        .defaultValue(new SettingColor(255, 25, 25, 255))
        .build()
    );

    private final Setting<Boolean> distanceColors = sgColors.add(new BoolSetting.Builder()
        .name("distance-colors")
        .description("Blend the color toward the distant color as distance increases.")
        .defaultValue(true)
        .build()
    );

    private final Setting<SettingColor> distantColor = sgColors.add(new ColorSetting.Builder()
        .name("distant-color")
        .description("Bounding box and tracer color at the distance threshold.")
        .defaultValue(new SettingColor(25, 25, 255, 255))
        .visible(distanceColors::get)
        .build()
    );

    private final Setting<Integer> distanceThreshold = sgColors.add(new IntSetting.Builder()
        .name("distance-colors-threshold")
        .description("Distance at which the distant color is fully applied.")
        .defaultValue(128)
        .range(1, 1024)
        .sliderRange(1, 1024)
        .visible(distanceColors::get)
        .build()
    );

    private final Set<Entity> scannedEntities = new HashSet<>();
    private int count;

    public MobGearESP() {
        super(Categories.Render, "MobGearESP", "Highlights mobs carrying player-like gear.");
    }

    @Override
    public void onActivate() {
        scannedEntities.clear();
        count = 0;
    }

    @Override
    public void onDeactivate() {
        scannedEntities.clear();
        count = 0;
    }

    @Override
    public String getInfoString() {
        return Integer.toString(count);
    }

    @EventHandler
    private void onPreTick(TickEvent.Pre event) {
        if (mc.world == null) {
            scannedEntities.clear();
            return;
        }
        scannedEntities.removeIf(entity -> mc.world.getEntityById(entity.getId()) != entity);
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        count = 0;
        if (mc.world == null || mc.player == null) return;

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || shouldSkip(living)) continue;

            if (scannedEntities.add(entity)) notifyDetected(living);
            drawBoundingBox(event, entity);
            if (tracers.get()) drawTracer(event, entity);
            count++;
        }
    }

    private boolean shouldSkip(LivingEntity entity) {
        if (entity instanceof PlayerEntity || entity == mc.getCameraEntity() && mc.options.getPerspective().isFirstPerson()) {
            return true;
        }
        return getPlayerItems(entity).isEmpty() || !EntityUtils.isInRenderDistance(entity);
    }

    private void notifyDetected(LivingEntity entity) {
        if (!chatFeedback.get()) return;

        StringBuilder message = new StringBuilder(entity.getType().getName().getString())
            .append(" found most likely wearing player gear");
        if (coordsInChat.get()) {
            message.append(" at ")
                .append(entity.getBlockX()).append(", ")
                .append(entity.getBlockY()).append(", ")
                .append(entity.getBlockZ());
        }
        if (itemsInChat.get()) {
            List<Item> matchedItems = getPlayerItems(entity);
            if (!matchedItems.isEmpty()) {
                message.append(" holding ");
                for (int i = 0; i < matchedItems.size(); i++) {
                    if (i > 0) message.append(", ");
                    message.append(matchedItems.get(i).getName().getString());
                }
            }
        }
        info("%s", message);
    }

    private void drawBoundingBox(Render3DEvent event, Entity entity) {
        SettingColor color = getColor(entity);
        if (color == null) return;

        SettingColor fill = new SettingColor(color);
        fill.a = (int) (fill.a * fillOpacity.get());

        double x = MathHelper.lerp(event.tickDelta, entity.lastRenderX, entity.getX()) - entity.getX();
        double y = MathHelper.lerp(event.tickDelta, entity.lastRenderY, entity.getY()) - entity.getY();
        double z = MathHelper.lerp(event.tickDelta, entity.lastRenderZ, entity.getZ()) - entity.getZ();
        event.renderer.box(entity.getBoundingBox().offset(x, y, z), fill, color, shapeMode.get(), 0);
    }

    private void drawTracer(Render3DEvent event, Entity entity) {
        SettingColor color = getColor(entity);
        if (color == null) return;

        double x = MathHelper.lerp(event.tickDelta, entity.lastRenderX, entity.getX());
        double y = MathHelper.lerp(event.tickDelta, entity.lastRenderY, entity.getY());
        double z = MathHelper.lerp(event.tickDelta, entity.lastRenderZ, entity.getZ());
        y += (entity.getBoundingBox().maxY - entity.getBoundingBox().minY) / 2.0;
        event.renderer.line(RenderUtils.center.x, RenderUtils.center.y, RenderUtils.center.z, x, y, z, color);
    }

    private SettingColor getColor(Entity entity) {
        double fade = fadeAlpha(entity);
        if (fade <= 0) return null;

        SettingColor base = monstersColor.get();
        SettingColor distant = distantColor.get();
        double blend = distanceColors.get()
            ? MathHelper.clamp(Math.sqrt(mc.player.squaredDistanceTo(entity)) / distanceThreshold.get(), 0, 1)
            : 0;

        return new SettingColor(
            (int) (base.r + (distant.r - base.r) * blend),
            (int) (base.g + (distant.g - base.g) * blend),
            (int) (base.b + (distant.b - base.b) * blend),
            (int) (base.a * fade)
        );
    }

    private double fadeAlpha(Entity entity) {
        if (fadeDistance.get() <= 0) return 1;
        double distanceSquared = PlayerUtils.squaredDistanceToCamera(
            entity.getX() + entity.getWidth() / 2,
            entity.getEyeY(),
            entity.getZ() + entity.getWidth() / 2
        );
        double fade = Math.sqrt(distanceSquared) / fadeDistance.get();
        if (fade >= 1) return 1;
        return fade <= 0.075 ? 0 : fade;
    }

    private List<Item> getPlayerItems(LivingEntity entity) {
        List<Item> found = new ArrayList<>();
        for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
            addIfMatching(found, entity.getEquippedStack(slot));
        }
        addIfMatching(found, entity.getEquippedStack(EquipmentSlot.MAINHAND));
        addIfMatching(found, entity.getEquippedStack(EquipmentSlot.OFFHAND));
        return found;
    }

    private void addIfMatching(List<Item> found, ItemStack stack) {
        Item item = stack.getItem();
        if (!items.get().contains(item)) return;
        if (enchants.get() && requiresEnchant(stack) && !passesEnchantFilter(stack)) return;
        found.add(item);
    }

    private boolean requiresEnchant(ItemStack stack) {
        return isArmor(stack)
            || isTool(stack)
            || stack.isIn(ItemTags.SWORDS)
            || stack.getItem() instanceof FishingRodItem
            || stack.getItem() instanceof FlintAndSteelItem
            || stack.getItem() instanceof MaceItem
            || stack.getItem() instanceof ShearsItem
            || stack.getItem() instanceof ShieldItem
            || stack.getItem() instanceof TridentItem;
    }

    private boolean passesEnchantFilter(ItemStack stack) {
        if (certainEnchants.get()) {
            if (isArmor(stack)) return hasRequiredEnchantments(stack, armorEnchants.get());
            if (isTool(stack)) return hasRequiredEnchantments(stack, toolEnchants.get());
            if (stack.isIn(ItemTags.SWORDS)) return hasRequiredEnchantments(stack, swordEnchants.get());
            if (stack.getItem() instanceof MaceItem) return hasRequiredEnchantments(stack, maceEnchants.get());
            if (stack.getItem() instanceof TridentItem) return hasRequiredEnchantments(stack, tridentEnchants.get());
            return true;
        }
        return !stack.isEnchantable() || !stack.getEnchantments().isEmpty();
    }

    private boolean hasRequiredEnchantments(ItemStack stack, Set<RegistryKey<Enchantment>> required) {
        for (RegistryKey<Enchantment> enchantment : required) {
            boolean present = stack.getEnchantments().getEnchantmentEntries().stream()
                .anyMatch(entry -> entry.getKey().matchesKey(enchantment));
            if (!present) return false;
        }
        return true;
    }

    private boolean isArmor(ItemStack stack) {
        return stack.isIn(ItemTags.HEAD_ARMOR)
            || stack.isIn(ItemTags.CHEST_ARMOR)
            || stack.isIn(ItemTags.LEG_ARMOR)
            || stack.isIn(ItemTags.FOOT_ARMOR);
    }

    private boolean isTool(ItemStack stack) {
        return stack.isIn(ItemTags.AXES)
            || stack.isIn(ItemTags.HOES)
            || stack.isIn(ItemTags.PICKAXES)
            || stack.isIn(ItemTags.SHOVELS)
            || stack.getItem() instanceof ShearsItem
            || stack.getItem() instanceof FlintAndSteelItem;
    }

    private static List<Item> defaultPlayerItems() {
        return List.of(
            Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS,
            Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS,
            Items.ELYTRA, Items.MACE,
            Items.DIAMOND_SWORD, Items.DIAMOND_AXE, Items.DIAMOND_PICKAXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE,
            Items.NETHERITE_SWORD, Items.NETHERITE_AXE, Items.NETHERITE_PICKAXE, Items.NETHERITE_SHOVEL, Items.NETHERITE_HOE,
            Items.ENCHANTED_GOLDEN_APPLE, Items.END_CRYSTAL, Items.ENDER_CHEST, Items.TOTEM_OF_UNDYING,
            Items.EXPERIENCE_BOTTLE, Items.SHULKER_BOX,
            Items.RED_SHULKER_BOX, Items.ORANGE_SHULKER_BOX, Items.YELLOW_SHULKER_BOX, Items.LIME_SHULKER_BOX,
            Items.GREEN_SHULKER_BOX, Items.CYAN_SHULKER_BOX, Items.LIGHT_BLUE_SHULKER_BOX, Items.BLUE_SHULKER_BOX,
            Items.PURPLE_SHULKER_BOX, Items.MAGENTA_SHULKER_BOX, Items.PINK_SHULKER_BOX, Items.WHITE_SHULKER_BOX,
            Items.LIGHT_GRAY_SHULKER_BOX, Items.GRAY_SHULKER_BOX, Items.BROWN_SHULKER_BOX, Items.BLACK_SHULKER_BOX
        );
    }
}
