package com.griefkit.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * 1.21.11専用のレンダリング系Mixin（Shader/Skybox/DroneCamera）を
 * 1.21.1環境では安全にスキップするためのMixinプラグイン。
 */
public class HunterBuddyPortMixinPlugin implements IMixinConfigPlugin {
    private static final boolean IS_MODERN_RENDER = detectModernRender();

    private static boolean detectModernRender() {
        try {
            String ver = FabricLoader.getInstance()
                .getModContainer("minecraft")
                .map(c -> c.getMetadata().getVersion().getFriendlyString())
                .orElse("1.21.11");
            // 1.21.11 (or >= 1.21.5) enables the 1.21.11 render mixins; 1.21.1 skips them cleanly.
            return ver.startsWith("1.21.11") || ver.startsWith("1.21.10") || ver.startsWith("1.21.9");
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return IS_MODERN_RENDER;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
