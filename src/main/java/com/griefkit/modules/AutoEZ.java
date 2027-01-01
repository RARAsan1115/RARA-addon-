package com.griefkit.modules;

import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.events.entity.EntityRemovedEvent;
import meteordevelopment.meteorclient.events.entity.player.AttackEntityEvent;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringListSetting;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class AutoEZ extends Module {
    private static final String SMALL_CAPS = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘqʀꜱᴛᴜᴠᴡxʏᴢ";
    private static final int CHAT_LIMIT = 256;
    private static final long CHAT_GAP = 1_500;
    private static final int MAX_PENDING = 5;
    private static final long ENGAGED_WINDOW_MS = 15_000L;

    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<List<String>> messages = sgGeneral.add(new StringListSetting.Builder()
        .name("messages")
        .description("Random kill messages, {name} is the player.")
        .defaultValue(List.of(
            "gg",
            "gg wp",
            "gf {name}",
            "ggs"
        ))
        .build()
    );

    private final Setting<Boolean> whisper = sgGeneral.add(new BoolSetting.Builder()
        .name("whisper")
        .description("Whispers the message to the player you killed.")
        .defaultValue(true)
        .onChanged(on -> {
            if (this.publicChat != null && on == this.publicChat.get()) this.publicChat.set(!on);
        })
        .build()
    );

    private final Setting<Boolean> publicChat = sgGeneral.add(new BoolSetting.Builder()
        .name("public-chat")
        .description("Sends the message in public chat instead.")
        .defaultValue(false)
        .onChanged(on -> {
            if (on == this.whisper.get()) this.whisper.set(!on);
        })
        .build()
    );

    private final Setting<String> suffix = sgGeneral.add(new StringSetting.Builder()
        .name("suffix")
        .description("Added after every whisper. Leave empty for none.")
        .defaultValue("| RARA utility")
        .visible(whisper::get)
        .build()
    );

    private final Setting<String> publicSuffix = sgGeneral.add(new StringSetting.Builder()
        .name("public-suffix")
        .description("Added after every public chat message. Leave empty for none.")
        .defaultValue("| RARA utility")
        .visible(publicChat::get)
        .build()
    );

    private final Setting<Boolean> smallCaps = sgGeneral.add(new BoolSetting.Builder()
        .name("small-caps")
        .description("Writes the suffix and the public suffix in small caps.")
        .defaultValue(true)
        .build()
    );

    private final Setting<String> command = sgGeneral.add(new StringSetting.Builder()
        .name("command")
        .description("Whisper command, without the slash.")
        .defaultValue("msg")
        .visible(whisper::get)
        .build()
    );

    private final Setting<Boolean> onPop = sgGeneral.add(new BoolSetting.Builder()
        .name("on-pop")
        .description("Also sends a message on enemy totem pops.")
        .defaultValue(false)
        .build()
    );

    private final Setting<List<String>> popMessages = sgGeneral.add(new StringListSetting.Builder()
        .name("pop-messages")
        .description("Random pop messages, {name} and {pops} filled in.")
        .defaultValue(List.of("{pops} down {name}", "pop {pops}"))
        .visible(onPop::get)
        .build()
    );

    private final Setting<Boolean> onlyEngaged = sgGeneral.add(new BoolSetting.Builder()
        .name("only-engaged")
        .description("Only triggers for players you recently attacked or nearby.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> delay = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("Ticks to wait after the kill before sending.")
        .defaultValue(20)
        .range(0, 200)
        .sliderRange(0, 100)
        .build()
    );

    private final List<Pending> pending = new ArrayList<>();
    private final Map<UUID, Integer> totemCounts = new ConcurrentHashMap<>();
    private final Map<UUID, Long> engagedTimes = new ConcurrentHashMap<>();
    private final Map<UUID, Long> deathCooldowns = new ConcurrentHashMap<>();
    private int last = -1;
    private long nextSendAt;

    private record Pending(String name, long at, int pops) {}

    public AutoEZ() {
        super(Categories.Combat, "AutoEZ", "Sends a message when you get a kill (Coyduck port).");
    }

    @Override
    public void onDeactivate() {
        reset();
    }

    private void reset() {
        pending.clear();
        totemCounts.clear();
        engagedTimes.clear();
        deathCooldowns.clear();
        last = -1;
        nextSendAt = 0;
    }

    @EventHandler
    private void onAttackEntity(AttackEntityEvent event) {
        if (event.entity instanceof PlayerEntity player && player != mc.player) {
            engagedTimes.put(player.getUuid(), Util.getMeasuringTimeMs());
        }
    }

    @EventHandler
    private void onPacketReceive(PacketEvent.Receive event) {
        if (mc.player == null || mc.world == null) return;
        if (event.packet instanceof EntityStatusS2CPacket packet) {
            Entity entity = packet.getEntity(mc.world);
            if (!(entity instanceof PlayerEntity player) || !enemy(player)) return;

            byte status = packet.getStatus();
            if (status == 35) {
                onTotemPop(player);
            } else if (status == 3) {
                onPlayerDeath(player);
            }
        }
    }

    @EventHandler
    private void onEntityRemoved(EntityRemovedEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (event.entity instanceof PlayerEntity player && enemy(player)) {
            if (player.isDead() || player.getHealth() <= 0.0f) {
                onPlayerDeath(player);
            } else {
                totemCounts.remove(player.getUuid());
            }
        }
    }

    private void onTotemPop(PlayerEntity player) {
        int pops = totemCounts.merge(player.getUuid(), 1, Integer::sum);
        if (!onPop.get() || !isAllowedTarget(player) || pending.size() >= MAX_PENDING) return;
        String name = player.getName().getString();
        pending.removeIf(entry -> entry.pops > 0 && entry.name.equals(name));
        pending.add(new Pending(name, Util.getMeasuringTimeMs() + delay.get() * 50L, Math.max(1, pops)));
    }

    private void onPlayerDeath(PlayerEntity player) {
        long now = Util.getMeasuringTimeMs();
        Long lastDeath = deathCooldowns.get(player.getUuid());
        if (lastDeath != null && now - lastDeath < 5000L) return;
        deathCooldowns.put(player.getUuid(), now);

        totemCounts.remove(player.getUuid());
        String name = player.getName().getString();
        pending.removeIf(entry -> entry.pops > 0 && entry.name.equals(name));
        if (!isAllowedTarget(player) || pending.size() >= MAX_PENDING) return;
        pending.add(new Pending(name, now + delay.get() * 50L, 0));
    }

    private boolean isAllowedTarget(PlayerEntity player) {
        if (!onlyEngaged.get()) return true;
        Long t = engagedTimes.get(player.getUuid());
        if (t != null && Util.getMeasuringTimeMs() - t <= ENGAGED_WINDOW_MS) return true;
        return mc.player != null && mc.player.distanceTo(player) <= 12.0f;
    }

    private boolean enemy(PlayerEntity player) {
        return mc.player != null && player != mc.player && !Friends.get().isFriend(player);
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        long now = Util.getMeasuringTimeMs();
        if (pending.isEmpty() || mc.getNetworkHandler() == null || now < nextSendAt) return;

        Pending first = pending.getFirst();
        if (first.at > now) return;
        pending.removeFirst();
        send(first.name, first.pops);
        nextSendAt = now + CHAT_GAP;
    }

    @EventHandler
    private void onGameLeft(GameLeftEvent event) {
        reset();
    }

    private void send(String name, int pops) {
        List<String> list = pops > 0 ? popMessages.get() : messages.get();
        if (list.isEmpty()) return;

        int index = ThreadLocalRandom.current().nextInt(list.size());
        if (list.size() > 1 && index == last) index = (index + 1) % list.size();
        last = index;

        String message = list.get(index).replace("{pops}", String.valueOf(pops));
        if (publicChat.get()) {
            String text = message.contains("{name}") ? message.replace("{name}", name) : message + " " + name;
            String line = text + tail(publicSuffix.get());
            mc.getNetworkHandler().sendChatMessage(line.length() > CHAT_LIMIT ? line.substring(0, CHAT_LIMIT) : line);
            return;
        }
        if (!whisper.get()) return;

        String body = message.replace("{name}", name) + tail(suffix.get());
        String prefix = command.get().trim() + " " + name + " ";
        int room = CHAT_LIMIT - prefix.length();
        if (body.length() > room) body = body.substring(0, room);
        mc.getNetworkHandler().sendChatCommand(prefix + body);
    }

    private String tail(String text) {
        if (text.isBlank()) return "";
        return " " + (smallCaps.get() ? smallCaps(text) : text);
    }

    private static String smallCaps(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (char c : text.toCharArray()) {
            char lower = Character.toLowerCase(c);
            out.append(lower >= 'a' && lower <= 'z' ? SMALL_CAPS.charAt(lower - 'a') : c);
        }
        return out.toString();
    }
}
