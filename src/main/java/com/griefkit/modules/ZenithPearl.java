package com.griefkit.modules;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/**
 * Watches the player's health and totem count and alerts a proxy account by
 * whisper (/w) or Discord webhook once either drops below the configured
 * thresholds. Only the player's own health/totem values and the configured
 * message are sent; no coordinates, server addresses or session data are
 * included.
 */
public class ZenithPearl extends Module {
    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .build();

    private static final String DEFAULT_MESSAGE = "Zenith Pearl: HP {hp}, totems {totems}";
    private static final int CHAT_LIMIT = 256;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<NotifyMode> mode = sgGeneral.add(new EnumSetting.Builder<NotifyMode>()
        .name("mode")
        .description("Send the alert by in-game whisper (/w) or to a Discord webhook.")
        .defaultValue(NotifyMode.Tell)
        .build()
    );

    private final Setting<Double> healthThreshold = sgGeneral.add(new DoubleSetting.Builder()
        .name("health-threshold")
        .description("Alert when total health (including absorption) drops below this many HP. 0 disables the health check.")
        .defaultValue(10.0)
        .min(0.0)
        .max(20.0)
        .sliderRange(0.0, 20.0)
        .build()
    );

    private final Setting<Integer> totemThreshold = sgGeneral.add(new IntSetting.Builder()
        .name("totem-threshold")
        .description("Alert when the carried totem count drops below this number. 0 disables the totem check.")
        .defaultValue(3)
        .min(0)
        .max(36)
        .sliderRange(0, 10)
        .build()
    );

    private final Setting<Integer> cooldown = sgGeneral.add(new IntSetting.Builder()
        .name("cooldown")
        .description("Seconds between alerts while the health or totem count stays below the thresholds.")
        .defaultValue(30)
        .min(5)
        .max(600)
        .sliderRange(5, 120)
        .build()
    );

    private final Setting<String> message = sgGeneral.add(new StringSetting.Builder()
        .name("load-msg")
        .description("Load Msg: alert text sent when the thresholds are reached. Placeholders: {hp} current health, {totems} carried totems, {player} your username.")
        .defaultValue(DEFAULT_MESSAGE)
        .build()
    );

    private final Setting<String> tellUser = sgGeneral.add(new StringSetting.Builder()
        .name("tell-user")
        .description("Proxy account username to whisper with /w in Tell mode.")
        .defaultValue("")
        .visible(() -> mode.get() == NotifyMode.Tell)
        .build()
    );

    private final Setting<String> webhookUrl = sgGeneral.add(new StringSetting.Builder()
        .name("webhook-url")
        .description("Discord webhook URL to POST the alert to in Webhook mode.")
        .defaultValue("")
        .visible(() -> mode.get() == NotifyMode.Webhook)
        .build()
    );

    private final Setting<String> webhookUsername = sgGeneral.add(new StringSetting.Builder()
        .name("webhook-username")
        .description("Display name used by the webhook message. Leave blank to use the webhook's default name.")
        .defaultValue("Zenith Pearl")
        .visible(() -> mode.get() == NotifyMode.Webhook)
        .build()
    );

    private boolean active;
    private long lastSentAt;
    private long lastWarnedAt;

    public ZenithPearl() {
        super(Categories.World, "zenith-pearl", "Alerts a proxy account by whisper (/w) or webhook when health or totems drop below set thresholds.");
    }

    @Override
    public void onActivate() {
        reset();
    }

    @Override
    public void onDeactivate() {
        reset();
    }

    @EventHandler
    private void onGameLeft(GameLeftEvent event) {
        reset();
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null) return;

        if (mc.player.isDead() || mc.player.getHealth() <= 0.0f) {
            active = false;
            return;
        }

        int totems = countTotems();
        float hp = mc.player.getHealth() + mc.player.getAbsorptionAmount();
        boolean lowHealth = hp < healthThreshold.get();
        boolean lowTotems = totems < totemThreshold.get();

        if (!lowHealth && !lowTotems) {
            active = false;
            return;
        }

        long now = System.currentTimeMillis();
        long interval = Math.max(1, cooldown.get()) * 1000L;
        if (active && now - lastSentAt < interval) return;

        active = true;
        lastSentAt = now;
        notifyProxy(totems, hp);
    }

    private void notifyProxy(int totems, float hp) {
        String text = formatMessage(totems, hp);
        switch (mode.get()) {
            case Tell -> sendTell(text);
            case Webhook -> sendWebhook(text);
        }
    }

    private String formatMessage(int totems, float hp) {
        String raw = message.get();
        if (raw == null || raw.isBlank()) raw = DEFAULT_MESSAGE;

        String playerName = mc.player != null ? mc.player.getName().getString() : "";
        return raw
            .replace("{hp}", String.format(Locale.ROOT, "%.1f", hp))
            .replace("{totems}", String.valueOf(totems))
            .replace("{player}", playerName);
    }

    private int countTotems() {
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
        }
        ItemStack offhand = mc.player.getOffHandStack();
        if (offhand.isOf(Items.TOTEM_OF_UNDYING)) count += offhand.getCount();
        return count;
    }

    private void sendTell(String text) {
        if (mc.getNetworkHandler() == null) return;

        String user = tellUser.get() == null ? "" : tellUser.get().trim();
        if (user.startsWith("@")) user = user.substring(1).trim();
        if (!user.matches("[A-Za-z0-9_]{1,16}")) {
            long now = System.currentTimeMillis();
            if (now - lastWarnedAt > 60_000L) {
                lastWarnedAt = now;
                warning("Tell user is invalid (1-16 letters, digits or underscore).");
            }
            return;
        }

        String body = text.replace('\n', ' ').replace('\r', ' ').trim();
        String prefix = "w " + user + " ";
        int room = CHAT_LIMIT - prefix.length();
        if (room <= 0) return;
        if (body.length() > room) body = body.substring(0, room);
        mc.getNetworkHandler().sendChatCommand(prefix + body);
    }

    private void sendWebhook(String text) {
        String url = webhookUrl.get() == null ? "" : webhookUrl.get().trim();
        if (url.isEmpty()) return;

        JsonObject payload = new JsonObject();
        String username = webhookUsername.get() == null ? "" : webhookUsername.get().trim();
        if (!username.isEmpty()) {
            payload.addProperty("username", username.length() > 80 ? username.substring(0, 80) : username);
        }
        payload.addProperty("content", text);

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

    private void reset() {
        active = false;
        lastSentAt = 0L;
        lastWarnedAt = 0L;
    }

    public enum NotifyMode {
        Tell,
        Webhook
    }
}
