package com.hunterbuddy.modules.stash;

import com.hunterbuddy.HunterBuddyAddon;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.util.math.ChunkPos;
import xaeroplus.module.ModuleManager;
import xaeroplus.module.impl.OldChunks;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class OldChunkGate {
    private static final String CHAT_PREFIX = "StashFinder";
    private static final String MODULE_OFF = "XaeroPlus's Old Chunks module is off";
    private static final String MODULE_UNREACHABLE = "XaeroPlus's Old Chunks module could not be reached";

    private final StashFilterSettings settings;
    private final Set<ChunkPos> pending = new HashSet<>();
    private boolean warned;

    public OldChunkGate(StashFilterSettings settings) {
        this.settings = settings;
    }

    public void reset() {
        pending.clear();
        warned = false;
    }

    public boolean defersScans() {
        return settings.oldChunksOnly.get();
    }

    public void defer(ChunkPos position) {
        pending.add(position);
    }

    public List<ChunkPos> drainAccepted() {
        List<ChunkPos> drained = new ArrayList<>(pending);
        pending.clear();
        drained.removeIf(position -> !isOld(position.x, position.z));
        return drained;
    }

    public boolean isOld(int chunkX, int chunkZ) {
        try {
            OldChunks module = ModuleManager.getModule(OldChunks.class);
            if (module == null) return warnUnavailable(MODULE_UNREACHABLE, null);
            if (!module.isEnabled()) return warnUnavailable(MODULE_OFF, null);
            return invokeIsOldChunk(module, chunkX, chunkZ);
        } catch (Throwable failure) {
            return warnUnavailable(MODULE_UNREACHABLE, failure);
        }
    }

    /**
     * XaeroPlus ships jars compiled against intermediary names, so its
     * {@code isOldChunk(int, int, RegistryKey)} signature cannot be linked directly:
     * javac would look for {@code class_1937}/{@code class_5321} in the named jar.
     * Calling it reflectively keeps the runtime contract intact.
     */
    private static boolean invokeIsOldChunk(Object module, int chunkX, int chunkZ) throws ReflectiveOperationException {
        net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
        Object dimension = mc.world == null ? null : mc.world.getRegistryKey();
        for (Method method : module.getClass().getMethods()) {
            if (!method.getName().equals("isOldChunk") || method.getParameterCount() != 3) continue;
            Class<?>[] types = method.getParameterTypes();
            if (types[0] != int.class || types[1] != int.class) continue;
            Object result = method.invoke(module, chunkX, chunkZ, dimension);
            return result instanceof Boolean bool && bool;
        }
        throw new NoSuchMethodException("isOldChunk(int, int, RegistryKey)");
    }

    private boolean warnUnavailable(String reason, Throwable failure) {
        if (warned) return false;
        warned = true;
        ChatUtils.warningPrefix(CHAT_PREFIX,
            "old-chunks-only is on but " + reason + " - nothing will be reported until it is available");
        if (failure instanceof Exception) HunterBuddyAddon.LOG.error("StashFinder old chunk check failed", failure);
        return false;
    }
}
