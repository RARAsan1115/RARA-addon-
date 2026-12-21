/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  meteordevelopment.meteorclient.systems.modules.Modules
 *  net.minecraft.registry.RegistryKey
 *  net.minecraft.text.Text
 *  net.minecraft.world.World
 *  xaero.map.highlight.ChunkHighlighter
 */
package com.griefkit.hud;

import com.griefkit.modules.PortalSkipFinder;
import java.util.List;
import java.util.function.BiFunction;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import xaero.map.highlight.ChunkHighlighter;

public class SkipperHud
extends ChunkHighlighter {
    private final BiFunction<Integer, Integer, Integer> colorProvider;

    public SkipperHud(BiFunction<Integer, Integer, Integer> colorProvider) {
        super(true);
        this.colorProvider = colorProvider;
    }

    public SkipperHud() {
        super(true);
        this.colorProvider = (chunkX, chunkZ) -> {
            PortalSkipFinder skipper = (PortalSkipFinder)Modules.get().get(PortalSkipFinder.class);
            return skipper != null && skipper.isActive() ? skipper.getXaeroColor((int)chunkX, (int)chunkZ) : 0;
        };
    }

    private PortalSkipFinder getActiveHighlighterPortalSkipFinder() {
        PortalSkipFinder skipper = (PortalSkipFinder)Modules.get().get(PortalSkipFinder.class);
        if (skipper == null || !skipper.isActive() || skipper.isNativeXaeroMapCoexistence()) {
            return null;
        }
        return skipper;
    }

    protected int[] getColors(RegistryKey<World> dimension, int chunkX, int chunkZ) {
        if (!World.NETHER.equals(dimension)) {
            return null;
        }
        PortalSkipFinder skipper = this.getActiveHighlighterPortalSkipFinder();
        if (skipper == null) {
            return null;
        }
        int color = skipper.getXaeroColor(chunkX, chunkZ);
        if (color == 0) {
            return null;
        }
        this.resultStore[0] = color;
        this.resultStore[1] = color;
        this.resultStore[2] = color;
        this.resultStore[3] = color;
        return this.resultStore;
    }

    public int calculateRegionHash(RegistryKey<World> dimension, int regionX, int regionZ) {
        if (!World.NETHER.equals(dimension)) {
            return 0;
        }
        PortalSkipFinder skipper = this.getActiveHighlighterPortalSkipFinder();
        if (skipper == null) {
            return 0;
        }
        int hash = 1;
        int startX = regionX * 32;
        int startZ = regionZ * 32;
        for (int chunkX = startX; chunkX < startX + 32; ++chunkX) {
            for (int chunkZ = startZ; chunkZ < startZ + 32; ++chunkZ) {
                hash = 31 * hash + skipper.getXaeroColor(chunkX, chunkZ);
            }
        }
        return hash;
    }

    public boolean regionHasHighlights(RegistryKey<World> dimension, int regionX, int regionZ) {
        if (!World.NETHER.equals(dimension)) {
            return false;
        }
        PortalSkipFinder skipper = this.getActiveHighlighterPortalSkipFinder();
        if (skipper == null) {
            return false;
        }
        int startX = regionX * 32;
        int startZ = regionZ * 32;
        for (int chunkX = startX; chunkX < startX + 32; ++chunkX) {
            for (int chunkZ = startZ; chunkZ < startZ + 32; ++chunkZ) {
                if (skipper.getXaeroColor(chunkX, chunkZ) == 0) continue;
                return true;
            }
        }
        return false;
    }

    public boolean chunkIsHighlit(RegistryKey<World> dimension, int chunkX, int chunkZ) {
        if (!World.NETHER.equals(dimension)) {
            return false;
        }
        PortalSkipFinder skipper = this.getActiveHighlighterPortalSkipFinder();
        return skipper != null && skipper.getXaeroColor(chunkX, chunkZ) != 0;
    }

    public Text getChunkHighlightSubtleTooltip(RegistryKey<World> dimension, int chunkX, int chunkZ) {
        return null;
    }

    public Text getChunkHighlightBluntTooltip(RegistryKey<World> dimension, int chunkX, int chunkZ) {
        return null;
    }

    public Text getBlockHighlightSubtleTooltip(RegistryKey<World> dimension, int blockX, int blockZ) {
        return null;
    }

    public Text getBlockHighlightBluntTooltip(RegistryKey<World> dimension, int blockX, int blockZ) {
        return null;
    }

    public void addMinimapBlockHighlightTooltips(List<Text> list, RegistryKey<World> dimension, int blockX, int blockZ, int width) {
    }
}

