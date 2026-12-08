package com.griefkit.modules;

import com.mojang.authlib.GameProfile;
import meteordevelopment.meteorclient.events.game.GameJoinedEvent;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringListSetting;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;
import net.minecraft.util.Util;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class Greeter extends Module {
    private static final long SEND_GAP_MS = 1_500L;
    private static final long INITIAL_LIST_GRACE_MS = 2_000L;
    private static final int MAX_PENDING = 20;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> greetLogin = sgGeneral.add(new BoolSetting.Builder()
        .name("greet-login")
        .description("Send a greeting when a player joins.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> greetLogout = sgGeneral.add(new BoolSetting.Builder()
        .name("greet-logout")
        .description("Send a message when a player leaves.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> friendOnly = sgGeneral.add(new BoolSetting.Builder()
        .name("friend-only")
        .description("Only greet players currently listed in Meteor's Friends.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Mode> mode = sgGeneral.add(new EnumSetting.Builder<Mode>()
        .name("mode")
        .description("Send messages publicly or privately using a tell command.")
        .defaultValue(Mode.Public)
        .build()
    );

    private final Setting<List<String>> loginMessages = sgGeneral.add(new StringListSetting.Builder()
        .name("login-messages")
        .description("Random join messages. Use {name} for the player's username.")
        .defaultValue(List.of("Welcome {name}!", "Hello {name}!"))
        .visible(greetLogin::get)
        .build()
    );

    private final Setting<List<String>> logoutMessages = sgGeneral.add(new StringListSetting.Builder()
        .name("logout-messages")
        .description("Random leave messages. Use {name} for the player's username.")
        .defaultValue(List.of("Goodbye {name}!", "See you later {name}!"))
        .visible(greetLogout::get)
        .build()
    );

    private final Setting<String> tellCommand = sgGeneral.add(new StringSetting.Builder()
        .name("tell-command")
        .description("Server command used for Tell mode, without the leading slash.")
        .defaultValue("msg")
        .visible(() -> mode.get() == Mode.Tell)
        .build()
    );

    private final ArrayDeque<PendingGreeting> pending = new ArrayDeque<>();
    private final Map<UUID, String> trackedPlayers = new HashMap<>();
    private String lastPattern;
    private long nextSendAt;
    private long startupGraceEndsAt;
    private boolean startupComplete;

    public Greeter() {
        super(Categories.Misc, "Greeter", "Sends configurable messages when players join or leave.");
    }

    @Override
    public void onActivate() {
        reset();
        if (mc.world != null) {
            seedPlayerList();
            startupComplete = true;
        }
    }

    @Override
    public void onDeactivate() {
        reset();
    }

    private void reset() {
        pending.clear();
        trackedPlayers.clear();
        lastPattern = null;
        nextSendAt = 0;
        startupGraceEndsAt = 0;
        startupComplete = false;
    }

    @EventHandler
    private void onGameJoined(GameJoinedEvent event) {
        seedPlayerList();
        startupComplete = false;
        startupGraceEndsAt = Util.getMeasuringTimeMs() + INITIAL_LIST_GRACE_MS;
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (mc.getNetworkHandler() == null) return;
        mc.execute(() -> handlePacket(event.packet));
    }

    private void handlePacket(Object packet) {
        if (mc.getNetworkHandler() == null) return;
        if (packet instanceof PlayerListS2CPacket playerListPacket
            && playerListPacket.getActions().contains(PlayerListS2CPacket.Action.ADD_PLAYER)) {
            for (PlayerListS2CPacket.Entry entry : playerListPacket.getEntries()) {
                UUID uuid = entry.profileId();
                if (uuid.equals(mc.getSession().getUuidOrNull())) continue;

                String username = getProfileName(entry.profile());
                boolean newlyAdded = !trackedPlayers.containsKey(uuid);
                trackedPlayers.put(uuid, username);
                if (newlyAdded && startupComplete && greetLogin.get() && isAllowedByFriendFilter(username)) {
                    enqueue(username, EventType.Login);
                }
            }
        } else if (packet instanceof PlayerRemoveS2CPacket removePacket) {
            for (UUID uuid : removePacket.profileIds()) {
                String username = trackedPlayers.remove(uuid);
                if (username != null && startupComplete && greetLogout.get() && isAllowedByFriendFilter(username)) {
                    enqueue(username, EventType.Logout);
                }
            }
        }
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        long now = Util.getMeasuringTimeMs();
        if (!startupComplete && startupGraceEndsAt != 0 && now >= startupGraceEndsAt) {
            startupComplete = true;
        }
        if (pending.isEmpty() || mc.getNetworkHandler() == null || mc.world == null) return;
        if (now < nextSendAt) return;

        PendingGreeting greeting = pending.removeFirst();
        send(greeting);
        nextSendAt = now + SEND_GAP_MS;
    }

    @EventHandler
    private void onGameLeft(GameLeftEvent event) {
        reset();
    }

    private void seedPlayerList() {
        if (mc.world == null) return;
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != mc.player) trackedPlayers.put(player.getUuid(), getProfileName(player.getGameProfile()));
        }
    }

    private String getProfileName(GameProfile profile) {
        //? if >=1.21.11 {
        return profile.name();
        //?} else {
        /*return profile.getName();
        *///?}
    }

    private boolean isAllowedByFriendFilter(String username) {
        return !friendOnly.get() || Friends.get().get(username) != null;
    }

    private void enqueue(String username, EventType type) {
        if (pending.size() >= MAX_PENDING || !isValidUsername(username)) return;
        pending.addLast(new PendingGreeting(username, type));
    }

    private void send(PendingGreeting greeting) {
        if (mc.getNetworkHandler() == null || mc.world == null) return;
        if (greeting.type == EventType.Login && !greetLogin.get()) return;
        if (greeting.type == EventType.Logout && !greetLogout.get()) return;

        List<String> configured = greeting.type == EventType.Login ? loginMessages.get() : logoutMessages.get();
        if (configured.isEmpty()) return;

        List<String> available = new ArrayList<>();
        for (String pattern : configured) {
            if (pattern != null && !pattern.isBlank() && !pattern.equals(lastPattern)) available.add(pattern);
        }
        if (available.isEmpty()) {
            for (String pattern : configured) {
                if (pattern != null && !pattern.isBlank()) available.add(pattern);
            }
        }
        if (available.isEmpty()) return;

        String pattern = available.get(ThreadLocalRandom.current().nextInt(available.size()));
        lastPattern = pattern;
        String message = sanitizeMessage(pattern.replace("{name}", greeting.username));

        if (mode.get() == Mode.Public) {
            mc.getNetworkHandler().sendChatMessage(message);
            return;
        }

        String command = sanitizeCommand(tellCommand.get());
        if (command.isEmpty()) return;
        String prefix = command + " " + greeting.username + " ";
        int room = 256 - prefix.length();
        if (room <= 0) return;
        if (message.length() > room) message = message.substring(0, room);
        mc.getNetworkHandler().sendChatCommand(prefix + message);
    }

    private static boolean isValidUsername(String username) {
        return username != null && username.matches("[A-Za-z0-9_]{1,16}");
    }

    private static String sanitizeMessage(String message) {
        if (message == null) return "";
        String result = message.replace('\n', ' ').replace('\r', ' ').trim();
        return result.length() > 256 ? result.substring(0, 256) : result;
    }

    private static String sanitizeCommand(String command) {
        if (command == null) return "";
        String result = command.trim();
        if (result.startsWith("/")) result = result.substring(1);
        if (result.isEmpty() || result.length() > 32 || !result.matches("[A-Za-z0-9_]+")) return "";
        return result;
    }

    private enum Mode {
        Public,
        Tell
    }

    private enum EventType {
        Login,
        Logout
    }

    private record PendingGreeting(String username, EventType type) {}
}
