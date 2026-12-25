package com.griefkit.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.griefkit.GriefKit;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.orbit.EventHandler;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Positions already reported by the portal scanners, kept on disk per account. New ones are written
 * at most once a minute, and when you leave or close the game, as each write is the whole list.
 * Ported from JJ's Tools.
 */
public final class SeenStore {
    private static final Gson GSON = new GsonBuilder().create();

    private static final Path ROOT = FabricLoader.getInstance().getGameDir().resolve("rara-addon");
    private static final Path ACCOUNTS = ROOT.resolve("accounts");

    /** file name to the set of packed positions it holds. */
    private static final Map<String, Set<Long>> CACHE = new ConcurrentHashMap<>();
    private static Path loadedFor;
    /** Files with finds not written yet. */
    private static final Set<String> UNSAVED = new HashSet<>();
    private static final long SAVE_EVERY = 60_000;
    private static long savedAt;
    private static boolean initialized;

    private SeenStore() {}

    public static void init() {
        if (initialized) return;
        initialized = true;
        MeteorClient.EVENT_BUS.subscribe(SeenStore.class);
        Runtime.getRuntime().addShutdownHook(new Thread(SeenStore::flush, "RARA portal finds"));
    }

    @EventHandler
    private static void onTick(TickEvent.Post event) {
        if (System.currentTimeMillis() - savedAt >= SAVE_EVERY) flush();
    }

    @EventHandler
    private static void onGameLeft(GameLeftEvent event) {
        flush();
    }

    private static synchronized void flush() {
        savedAt = System.currentTimeMillis();
        if (loadedFor == null) {
            UNSAVED.clear();
            return;
        }
        for (String name : UNSAVED) write(name, CACHE.get(name));
        UNSAVED.clear();
    }

    private static Path forAccount() {
        UUID id = null;
        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc != null && mc.getSession() != null) {
            try {
                id = mc.getSession().getUuidOrNull();
            } catch (Throwable ignored) {
                // Some auth setups hand back a malformed uuid; the fallback below covers it.
            }
        }

        return ACCOUNTS.resolve(id == null ? "offline" : id.toString());
    }

    private static synchronized Set<Long> set(String name) {
        Path current = forAccount();

        // Switching account must not inherit the previous one's history.
        if (loadedFor == null || !loadedFor.equals(current)) {
            if (loadedFor != null) flush();
            CACHE.clear();
            loadedFor = current;
        }

        return CACHE.computeIfAbsent(name, SeenStore::read);
    }

    private static Set<Long> read(String name) {
        Path path = loadedFor.resolve(name + ".json");
        if (!Files.exists(path)) return new HashSet<>();

        try (Reader reader = Files.newBufferedReader(path)) {
            Set<Long> set = GSON.fromJson(reader, new TypeToken<Set<Long>>() {}.getType());
            return set == null ? new HashSet<>() : set;
        } catch (Exception e) {
            GriefKit.LOG.error("Could not read {}.json", name, e);
            setAside(path);
            return new HashSet<>();
        }
    }

    private static void setAside(Path path) {
        try {
            Files.copy(path, path.resolveSibling(path.getFileName() + ".damaged"), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            GriefKit.LOG.warn("Could not keep a copy of the damaged {}.json", path.getFileName(), e);
        }
    }

    private static void write(String name, Set<Long> set) {
        if (loadedFor == null || set == null) return;
        Path path = loadedFor.resolve(name + ".json");
        try {
            Files.createDirectories(path.getParent());
            Path temp = path.resolveSibling(path.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(temp)) {
                GSON.toJson(set, writer);
            }
            try {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception atomicNotSupported) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            GriefKit.LOG.error("Could not write {}.json", name, e);
        }
    }

    /** Records a position and says whether it was new. */
    public static synchronized boolean addIfNew(String name, String dimension, BlockPos pos) {
        Set<Long> set = set(key(name, dimension));

        if (!set.add(pos.asLong())) return false;

        UNSAVED.add(key(name, dimension));
        return true;
    }

    public static synchronized boolean contains(String name, String dimension, BlockPos pos) {
        return set(key(name, dimension)).contains(pos.asLong());
    }

    public static synchronized void clear(String name, String dimension) {
        String key = key(name, dimension);
        set(key).clear();
        write(key, CACHE.get(key));
        UNSAVED.remove(key);
    }

    public static synchronized int size(String name, String dimension) {
        return set(key(name, dimension)).size();
    }

    private static String key(String name, String dimension) {
        return name + "-" + dimension;
    }
}
