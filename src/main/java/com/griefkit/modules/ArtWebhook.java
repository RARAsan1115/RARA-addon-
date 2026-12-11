package com.griefkit.modules;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.griefkit.GriefKit;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.type.BannerPatternsComponent;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Scans loaded chunks for banners (block entities) and loaded item frames for
 * filled maps, then reports new discoveries to separate Discord webhooks.
 *
 * <p>Banner dedupe is keyed by the pattern (base colour + layers) so the same
 * pattern is never sent twice, even at another base. Map dedupe is keyed by the
 * dimension, the frame position and the map id, so the same frame is only sent
 * once but swapping the map inside it reports again.</p>
 */
public class ArtWebhook extends Module {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();
    private static final ExecutorService SENDER = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "RaraArtWebhook");
        thread.setDaemon(true);
        return thread;
    });

    private static final String BANNER_PREFIX = "B|";
    private static final String MAP_PREFIX = "M|";

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> sendBanners = sgGeneral.add(new BoolSetting.Builder()
        .name("send-banners")
        .description("Report banner patterns found in loaded chunks.")
        .defaultValue(true)
        .build()
    );

    private final Setting<String> bannerWebhookUrl = sgGeneral.add(new StringSetting.Builder()
        .name("banner-webhook-url")
        .description("Discord webhook URL used for banner alerts.")
        .defaultValue("")
        .build()
    );

    private final Setting<Boolean> sendMaps = sgGeneral.add(new BoolSetting.Builder()
        .name("send-maps")
        .description("Report filled maps found in loaded item frames.")
        .defaultValue(true)
        .build()
    );

    private final Setting<String> mapWebhookUrl = sgGeneral.add(new StringSetting.Builder()
        .name("map-webhook-url")
        .description("Discord webhook URL used for map alerts.")
        .defaultValue("")
        .build()
    );

    private final Setting<Boolean> sendImage = sgGeneral.add(new BoolSetting.Builder()
        .name("send-image")
        .description("Render and attach a PNG image of the banner or map.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> sendCoords = sgGeneral.add(new BoolSetting.Builder()
        .name("send-coords")
        .description("Include coordinates and dimension in the webhook message.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> scanRadius = sgGeneral.add(new IntSetting.Builder()
        .name("scan-radius")
        .description("Chunk radius around the player to scan. Only loaded chunks can be scanned.")
        .defaultValue(8)
        .range(1, 320)
        .sliderRange(1, 320)
        .build()
    );

    private final Set<String> seenKeys = new HashSet<>();
    private Path saveFile;
    private int scanIndex;
    private boolean seenDirty;

    public ArtWebhook() {
        super(Categories.World, "art-webhook", "Reports new banner patterns and framed maps to separate Discord webhooks.");
    }

    @Override
    public void onActivate() {
        saveFile = new File(new File(MeteorClient.FOLDER, "rara"), "art_seen.json").toPath();
        scanIndex = 0;
        seenDirty = false;
        seenKeys.clear();
        loadSeen();
    }

    @Override
    public void onDeactivate() {
        saveSeen();
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.player == null || mc.world == null) return;

        boolean scanBanners = sendBanners.get() && !bannerWebhookUrl.get().trim().isEmpty();
        boolean scanMaps = sendMaps.get() && !mapWebhookUrl.get().trim().isEmpty();
        if (!scanBanners && !scanMaps) return;

        if (scanBanners) scanBannersTick();
        if (scanMaps) scanMapsTick();

        if (seenDirty) saveSeen();
    }

    // ── Banners ────────────────────────────────────────────────────

    private void scanBannersTick() {
        int playerChunkX = mc.player.getBlockPos().getX() >> 4;
        int playerChunkZ = mc.player.getBlockPos().getZ() >> 4;

        // Always check the chunk the player is standing in so a banner placed
        // nearby is reported on the next tick.
        scanChunk(playerChunkX, playerChunkZ);

        // Round-robin over the rest of the configured area, one chunk per tick.
        int radius = scanRadius.get();
        int diameter = radius * 2 + 1;
        int index = Math.floorMod(scanIndex++, diameter * diameter);
        int chunkX = playerChunkX - radius + (index % diameter);
        int chunkZ = playerChunkZ - radius + (index / diameter);

        if (chunkX != playerChunkX || chunkZ != playerChunkZ) {
            scanChunk(chunkX, chunkZ);
        }
    }

    private void scanChunk(int chunkX, int chunkZ) {
        if (!mc.world.isChunkLoaded(chunkX, chunkZ)) return;

        WorldChunk chunk = mc.world.getChunk(chunkX, chunkZ);
        if (chunk == null) return;

        for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
            if (entry.getValue() instanceof BannerBlockEntity banner) {
                handleBanner(banner, entry.getKey());
            }
        }
    }

    private void handleBanner(BannerBlockEntity banner, BlockPos pos) {
        String key = BANNER_PREFIX + buildBannerKey(banner);
        if (!seenKeys.add(key)) return;

        seenDirty = true;

        String message = buildBannerMessage(pos, banner);
        byte[] image = null;

        if (sendImage.get()) {
            try {
                image = ArtRenderer.renderBanner(banner);
            } catch (Exception e) {
                warning("Could not render banner image: %s", e.getMessage());
            }
        }

        final byte[] payloadImage = image;
        final String url = bannerWebhookUrl.get().trim();
        SENDER.submit(() -> sendToDiscord(url, message, payloadImage, "banner.png"));
    }

    /**
     * The dedupe key contains the base colour and every layer (pattern asset id
     * plus layer colour). Position is deliberately not part of the key.
     */
    private String buildBannerKey(BannerBlockEntity banner) {
        StringBuilder sb = new StringBuilder();
        sb.append(banner.getColorForState().name()).append('|');

        BannerPatternsComponent patterns = banner.getPatterns();
        if (patterns != null) {
            for (BannerPatternsComponent.Layer layer : patterns.layers()) {
                sb.append(layer.pattern().value().assetId())
                    .append(':').append(layer.color().name()).append(';');
            }
        }

        return sb.toString();
    }

    private String buildBannerMessage(BlockPos pos, BannerBlockEntity banner) {
        StringBuilder sb = new StringBuilder();
        sb.append("🚩 **New Banner Pattern**\n");

        if (sendCoords.get()) {
            sb.append("📍 **Coords:** `")
                .append(pos.getX()).append(", ")
                .append(pos.getY()).append(", ")
                .append(pos.getZ()).append("`\n");
            sb.append("🌍 **Dimension:** `").append(dimensionId()).append("`\n");
        }

        sb.append("🎨 **Base:** ").append(formatName(banner.getColorForState().name())).append('\n');

        BannerPatternsComponent patterns = banner.getPatterns();
        if (patterns != null && !patterns.layers().isEmpty()) {
            int i = 1;
            for (BannerPatternsComponent.Layer layer : patterns.layers()) {
                sb.append("**Pattern ").append(i++).append(":** ")
                    .append(formatName(layer.color().name())).append(' ')
                    .append(formatName(layer.pattern().value().assetId().getPath())).append('\n');
            }
        } else {
            sb.append("**Pattern:** Plain (no patterns)\n");
        }

        return sb.toString().trim();
    }

    // ── Maps (item frames) ─────────────────────────────────────────

    private void scanMapsTick() {
        // Item frames only exist on the client while their chunk is loaded, so
        // the configured radius is effectively capped by the client view distance.
        double range = (double) scanRadius.get() * 16.0;
        double maxDistanceSq = range * range;

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof ItemFrameEntity frame)) continue;
            if (frame.squaredDistanceTo(mc.player) > maxDistanceSq) continue;
            handleFrame(frame);
        }
    }

    private void handleFrame(ItemFrameEntity frame) {
        ItemStack stack = frame.getHeldItemStack();
        if (!(stack.getItem() instanceof FilledMapItem)) return;

        MapIdComponent mapId = frame.getMapId(stack);
        if (mapId == null) return;

        BlockPos pos = frame.getBlockPos();
        String key = MAP_PREFIX + dimensionId() + '|' + pos.asLong() + '|' + mapId.id();
        if (!seenKeys.add(key)) return;

        seenDirty = true;

        MapState mapState = FilledMapItem.getMapState(stack, mc.world);
        String message = buildMapMessage(pos, mapId, mapState);
        byte[] image = null;

        if (sendImage.get() && mapState != null) {
            try {
                image = ArtRenderer.renderMap(mapState);
            } catch (Exception e) {
                warning("Could not render map image: %s", e.getMessage());
            }
        }

        final byte[] payloadImage = image;
        final String url = mapWebhookUrl.get().trim();
        SENDER.submit(() -> sendToDiscord(url, message, payloadImage, "map.png"));
    }

    private String buildMapMessage(BlockPos pos, MapIdComponent mapId, MapState mapState) {
        StringBuilder sb = new StringBuilder();
        sb.append("🗺️ **New Map**\n");

        if (sendCoords.get()) {
            sb.append("📍 **Coords:** `")
                .append(pos.getX()).append(", ")
                .append(pos.getY()).append(", ")
                .append(pos.getZ()).append("`\n");
            sb.append("🌍 **Dimension:** `").append(dimensionId()).append("`\n");
        }

        sb.append("🆔 **Map ID:** ").append(mapId.id()).append('\n');

        if (mapState != null) {
            sb.append("📐 **Scale:** ").append(mapState.scale).append('\n');
            sb.append("🧭 **Center:** `")
                .append(mapState.centerX).append(", ")
                .append(mapState.centerZ).append("`\n");
        }

        return sb.toString().trim();
    }

    // ── Shared ─────────────────────────────────────────────────────

    private String dimensionId() {
        return mc.world.getRegistryKey().getValue().toString();
    }

    private static String formatName(String raw) {
        StringBuilder sb = new StringBuilder();
        for (String word : raw.replace('_', ' ').split(" ")) {
            if (word.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(word.charAt(0)))
                .append(word.substring(1).toLowerCase(Locale.ROOT));
        }
        return sb.toString();
    }

    private void sendToDiscord(String url, String message, byte[] image, String fileName) {
        if (url.isEmpty()) return;

        try {
            JsonObject payload = new JsonObject();
            payload.addProperty("content", message);
            String json = GSON.toJson(payload);

            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(15));

            if (image == null) {
                builder.header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
            } else {
                String boundary = "RaraArt" + System.nanoTime();
                byte[] body = buildMultipart(boundary, json, image, fileName);
                builder.header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(body));
            }

            HttpResponse<Void> response = HTTP_CLIENT.send(
                builder.build(),
                HttpResponse.BodyHandlers.discarding()
            );

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                GriefKit.LOG.warn("ArtWebhook: Discord returned HTTP {}", response.statusCode());
            }
        } catch (Exception e) {
            GriefKit.LOG.warn("ArtWebhook: failed to send to Discord: {}", e.getMessage());
        }
    }

    private static byte[] buildMultipart(String boundary, String json, byte[] image, String fileName) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        write(out, "--" + boundary + "\r\n");
        write(out, "Content-Disposition: form-data; name=\"payload_json\"\r\n");
        write(out, "Content-Type: application/json\r\n\r\n");
        write(out, json);
        write(out, "\r\n--" + boundary + "\r\n");
        write(out, "Content-Disposition: form-data; name=\"file\"; filename=\"" + fileName + "\"\r\n");
        write(out, "Content-Type: image/png\r\n\r\n");
        out.write(image);
        write(out, "\r\n--" + boundary + "--\r\n");

        return out.toByteArray();
    }

    private static void write(ByteArrayOutputStream out, String value) throws IOException {
        out.write(value.getBytes(StandardCharsets.UTF_8));
    }

    private void loadSeen() {
        if (saveFile == null) return;

        boolean loaded = loadSeenFile(saveFile, null);
        if (loaded) return;

        // Migrate the previous banner-only file so already reported patterns
        // are not sent again after the rename.
        Path legacy = saveFile.getParent().resolve("banners_seen.json");
        loadSeenFile(legacy, BANNER_PREFIX);
    }

    private boolean loadSeenFile(Path file, String prefix) {
        if (!Files.exists(file)) return false;

        try {
            JsonElement root = JsonParser.parseString(Files.readString(file));
            if (!root.isJsonArray()) return false;

            for (JsonElement element : root.getAsJsonArray()) {
                String key = element.getAsString();
                seenKeys.add(prefix == null ? key : prefix + key);
            }
            return true;
        } catch (Exception e) {
            GriefKit.LOG.warn("ArtWebhook: failed to load seen art from {}: {}", file.getFileName(), e.getMessage());
            return false;
        }
    }

    private void saveSeen() {
        if (saveFile == null) return;
        seenDirty = false;

        try {
            Files.createDirectories(saveFile.getParent());
            JsonArray array = new JsonArray();
            for (String key : seenKeys) array.add(key);
            Files.writeString(saveFile, GSON.toJson(array));
        } catch (IOException e) {
            GriefKit.LOG.warn("ArtWebhook: failed to save seen art: {}", e.getMessage());
        }
    }
}
