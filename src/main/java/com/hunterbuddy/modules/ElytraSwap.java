package com.hunterbuddy.modules;

import com.hunterbuddy.HunterBuddyAddon;
import meteordevelopment.meteorclient.systems.modules.Module;

/**
 * Compile-time compatibility placeholder for an optional HunterBuddy module that the
 * SpawnerFarm-only port does not ship.
 *
 * <p>It is never registered with Meteor, so {@code Modules.get().get(ElytraSwap.class)}
 * returns {@code null} and SpawnerDetector's original "module not installed" guards stay
 * intact. Registering it later is enough to re-enable the hand-off.</p>
 */
public class ElytraSwap extends Module {
    public ElytraSwap() {
        super(HunterBuddyAddon.SPAWNER_FARM, "spawner-farm-compat-elytra-swap", "Compatibility placeholder (never registered).");
    }

    public void setChestplateHold(boolean hold) {}
}
