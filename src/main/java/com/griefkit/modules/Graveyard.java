package com.griefkit.modules;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.Renderer3D;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.ItemListSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.NametagUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3d;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class Graveyard extends Module {
    public enum Mode {
        GRAVEYARD,
        HUNTERBUDDY
    }

    private static final long XP_NOTIFY_COOLDOWN_MS = 3_000L;

    private static final double HB_CORE_HALF_WIDTH = 0.06;
    private static final double HB_HALO_HALF_WIDTH = 0.3;
    private static final double HB_HALO_ALPHA_SCALE = 0.12;
    private static final double HB_SOLID_HEIGHT = 40.0;
    private static final double HB_BASE_OFFSET = -0.5;
    private static final double HB_CUBE_HALF_SIZE = 0.2;
    private static final double HB_CUBE_LIFT = 0.1;
    private static final double HB_LABEL_LIFT = 1.0;
    private static final int HB_MAX_LABELS = 5;
    private static final int HB_LABEL_PADDING = 2;
    private static final int HB_LABEL_TEXT_HEIGHT = 8;
    private static final int HB_LABEL_BACKGROUND = new Color(0, 0, 0, 150).getPacked();

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();
    private static final Gson GSON = new Gson();

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgEnchantment = settings.createGroup("Enchantment Filter");
    private final SettingGroup sgHunterBuddy = settings.createGroup("HunterBuddy");
    private final SettingGroup sgWebhook = settings.createGroup("Webhook");

    private final Setting<Mode> mode = sgGeneral.add(new EnumSetting.Builder<Mode>()
        .name("mode")
        .description("Graveyard: the original simple beams. HunterBuddy: crossed-plane beams with halo, marker cube and labels.")
        .defaultValue(Mode.GRAVEYARD)
        .build()
    );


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
        .description("Only detect enchanted items (even if they are not in the whitelist); plain enchantable gear is skipped, while non-enchantable whitelisted items still show.")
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

    private final Setting<Integer> hunterBuddyBeamHeight = sgHunterBuddy.add(new IntSetting.Builder()
        .name("hb-beam-height")
        .description("Beam height in blocks above the item, HunterBuddy style.")
        .defaultValue(128)
        .range(1, 512)
        .sliderRange(16, 320)
        .visible(() -> mode.get() == Mode.HUNTERBUDDY && showBeam.get())
        .build()
    );

    private final Setting<Boolean> hunterBuddyThroughWalls = sgHunterBuddy.add(new BoolSetting.Builder()
        .name("hb-through-walls")
        .description("HunterBuddy beams show through terrain.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HUNTERBUDDY && showBeam.get())
        .build()
    );

    private final Setting<Boolean> hunterBuddyLabels = sgHunterBuddy.add(new BoolSetting.Builder()
        .name("hb-labels")
        .description("Shows name, count and distance above the closest items, HunterBuddy style.")
        .defaultValue(true)
        .visible(() -> mode.get() == Mode.HUNTERBUDDY && showBeam.get())
        .build()
    );

    private final Setting<Boolean> webhookEnabled = sgWebhook.add(new BoolSetting.Builder()
        .name("webhook-enabled")
        .description("Send a Discord-compatible webhook when a matching item is found on the ground.")
        .defaultValue(false)
        .build()
    );

    private final Setting<String> webhookUrl = sgWebhook.add(new StringSetting.Builder()
        .name("webhook-url")
        .description("Webhook URL to POST item-drop notifications to. Only the item name and count are sent.")
        .defaultValue("")
        .wide()
        .visible(webhookEnabled::get)
        .build()
    );

    private final Setting<String> webhookMention = sgWebhook.add(new StringSetting.Builder()
        .name("webhook-mention")
        .description("Optional mention to prepend to the webhook message (for example a role or user ID).")
        .defaultValue("")
        .visible(webhookEnabled::get)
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
            return shouldShow(stack);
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

        if (mode.get() == Mode.HUNTERBUDDY) {
            renderHunterBuddy(event);
        } else {
            renderDefault(event);
        }
    }

    private void renderDefault(Render3DEvent event) {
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

    private void renderHunterBuddy(Render3DEvent event) {
        Renderer3D renderer = hunterBuddyRenderer(event);
        boolean useSeparateColor = separateEnchantedColor.get() && !enchantedOnly.get();

        for (ItemEntity item : itemsToRender) {
            SettingColor color = useSeparateColor && isEnchanted(item.getStack())
                ? enchantedBeamColor.get()
                : beamColor.get();
            Vec3d at = item.getLerpedPos(event.tickDelta);
            drawHunterBuddyBeam(renderer, at, color);
            drawHunterBuddyCube(renderer, at, color);
        }

        if (detectXpOrbs.get()) {
            double halfWidth = beamWidth.get() / 2.0;
            double topOfWorld = mc.world.getHeight();
            for (ExperienceOrbEntity orb : xpOrbsToRender) {
                drawBeam(event, new Vec3d(orb.getX(), orb.getY(), orb.getZ()), halfWidth, topOfWorld, xpBeamColor.get());
            }
        }
    }

    @EventHandler
    private void onRender2D(Render2DEvent event) {
        if (mc.world == null || mc.player == null) return;
        if (mode.get() != Mode.HUNTERBUDDY || !showBeam.get() || !hunterBuddyLabels.get()) return;

        List<ItemEntity> sorted = new ArrayList<>(itemsToRender);
        sorted.sort(Comparator.comparingDouble(mc.player::squaredDistanceTo));

        int count = Math.min(HB_MAX_LABELS, sorted.size());
        for (int i = 0; i < count; i++) drawHunterBuddyLabel(event, sorted.get(i));
    }

    private Renderer3D hunterBuddyRenderer(Render3DEvent event) {
        if (!hunterBuddyThroughWalls.get()) {
            //? if >=1.21.9 {
            return event.depthRenderer;
            //?}
        }
        return event.renderer;
    }

    private void drawHunterBuddyBeam(Renderer3D renderer, Vec3d at, SettingColor color) {
        Color halo = new Color(color.r, color.g, color.b, (int) Math.round(color.a * HB_HALO_ALPHA_SCALE));
        drawHunterBuddyBeamLayer(renderer, at, HB_CORE_HALF_WIDTH, color);
        drawHunterBuddyBeamLayer(renderer, at, HB_HALO_HALF_WIDTH, halo);
    }

    private void drawHunterBuddyBeamLayer(Renderer3D renderer, Vec3d at, double halfWidth, Color color) {
        double bottom = at.y + HB_BASE_OFFSET;
        double top = at.y + hunterBuddyBeamHeight.get();
        double solidTop = Math.min(at.y + HB_SOLID_HEIGHT, top);

        drawHunterBuddyCrossedPlanes(renderer, at, halfWidth, bottom, solidTop, color, color);
        if (solidTop < top) {
            Color clear = new Color(color.r, color.g, color.b, 0);
            drawHunterBuddyCrossedPlanes(renderer, at, halfWidth, solidTop, top, clear, color);
        }
    }

    private static void drawHunterBuddyCrossedPlanes(
        Renderer3D renderer, Vec3d at, double halfWidth, double bottom, double top, Color topColor, Color bottomColor
    ) {
        renderer.gradientQuadVertical(
            at.x - halfWidth, bottom, at.z - halfWidth, at.x + halfWidth, top, at.z + halfWidth, topColor, bottomColor);
        renderer.gradientQuadVertical(
            at.x - halfWidth, bottom, at.z + halfWidth, at.x + halfWidth, top, at.z - halfWidth, topColor, bottomColor);
    }

    private static void drawHunterBuddyCube(Renderer3D renderer, Vec3d at, Color color) {
        double y = at.y + HB_CUBE_LIFT;
        renderer.box(
            at.x - HB_CUBE_HALF_SIZE, y, at.z - HB_CUBE_HALF_SIZE,
            at.x + HB_CUBE_HALF_SIZE, y + 2 * HB_CUBE_HALF_SIZE, at.z + HB_CUBE_HALF_SIZE,
            color, color, ShapeMode.Both, 0);
    }

    private void drawHunterBuddyLabel(Render2DEvent event, ItemEntity item) {
        Vec3d at = item.getLerpedPos(event.tickDelta);
        Vec3d player = mc.player.getLerpedPos(event.tickDelta);
        Vector3d screen = new Vector3d(at.x, at.y + HB_LABEL_LIFT, at.z);
        if (!NametagUtils.to2D(screen, 1.0)) return;

        String text = describe(item.getStack(), at.distanceTo(player));
        int width = mc.textRenderer.getWidth(text);
        SettingColor color = beamColor.get();

        NametagUtils.begin(screen, event.drawContext);
        event.drawContext.fill(
            -width / 2 - HB_LABEL_PADDING, -HB_LABEL_PADDING,
            width / 2 + HB_LABEL_PADDING, HB_LABEL_TEXT_HEIGHT + HB_LABEL_PADDING,
            HB_LABEL_BACKGROUND);
        event.drawContext.drawText(
            mc.textRenderer, text, -width / 2, 0, new Color(color.r, color.g, color.b, 255).getPacked(), true);
        NametagUtils.end(event.drawContext);
    }

    private static String describe(ItemStack stack, double distance) {
        String count = stack.getCount() > 1 ? " x" + stack.getCount() : "";
        return stack.getName().getString() + count + " · " + Math.round(distance) + "m";
    }

    private void drawBeam(Render3DEvent event, Vec3d position, double halfWidth, double topOfWorld, SettingColor color) {
        Box beam = new Box(
            position.x - halfWidth, position.y, position.z - halfWidth,
            position.x + halfWidth, topOfWorld, position.z + halfWidth
        );
        event.renderer.box(beam, color, color, ShapeMode.Both, 0);
    }

    private boolean shouldShow(ItemStack stack) {
        if (stack.isEmpty()) return false;

        boolean whitelisted = whitelistedItems.get().contains(stack.getItem());
        if (!enchantedOnly.get()) return whitelisted;

        // Enchanted items always show, even when the item itself is not whitelisted
        // (for example an enchanted book or an enchanted item from another plugin).
        if (isEnchanted(stack)) return true;

        // In enchanted-only mode, plain enchantable gear is skipped, but
        // non-enchantable whitelisted items (totem, rockets, shulkers, ...) still show.
        return whitelisted && !isEnchantableEquipment(stack);
    }

    /**
     * Items that can carry enchantments on both supported versions. 1.21.11 moved
     * enchantability to an explicit item component, but ItemStack#isEnchantable()
     * handles both backends (1.21.1 delegates to Item#isEnchantable).
     */
    private static boolean isEnchantableEquipment(ItemStack stack) {
        return stack.isEnchantable();
    }

    private boolean isEnchanted(ItemStack stack) {
        // EnchantmentHelper checks both ENCHANTMENTS and STORED_ENCHANTMENTS
        // (enchanted books, plugin items). Check the components directly as
        // well, then fall back to the glint override and glint flag so items
        // that only look enchanted are still detected reliably.
        if (EnchantmentHelper.hasEnchantments(stack)) return true;
        if (!stack.getOrDefault(DataComponentTypes.ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT).isEmpty()) return true;
        if (!stack.getOrDefault(DataComponentTypes.STORED_ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT).isEmpty()) return true;
        Boolean glintOverride = stack.get(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE);
        if (glintOverride != null && glintOverride) return true;
        return stack.hasGlint();
    }

    private void notifyIfNew(ItemEntity item) {
        if (!notifiedItemEntities.add(item.getId())) return;

        if (notification.get()) {
            info("Found: %s", item.getStack().getName().getString());
            mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.0f);
        }

        if (webhookEnabled.get()) sendItemWebhook(item.getStack());
    }

    /**
     * Benign item-drop notification: item name and count only. Deliberately
     * never sends session tokens, coordinates, server addresses or IP data.
     */
    private void sendItemWebhook(ItemStack stack) {
        String url = webhookUrl.get().trim();
        if (url.isEmpty()) return;

        String name = stack.getName().getString();
        if (stack.getCount() > 1) name += " x" + stack.getCount();

        String mention = webhookMention.get().trim();
        String content = (mention.isEmpty() ? "" : mention + " ") + "**" + name + "** found on ground";

        JsonObject payload = new JsonObject();
        payload.addProperty("content", content);

        HttpRequest request;
        try {
            request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(payload)))
                .build();
        } catch (Exception e) {
            warning("Webhook URL is invalid.");
            return;
        }

        CompletableFuture.runAsync(() -> {
            try {
                HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.discarding());
            } catch (Exception ignored) {
            }
        });
    }

    private void clearState() {
        notifiedItemEntities.clear();
        itemsToRender.clear();
        xpOrbsToRender.clear();
        lastXpNotifyTime = 0;
    }
}
