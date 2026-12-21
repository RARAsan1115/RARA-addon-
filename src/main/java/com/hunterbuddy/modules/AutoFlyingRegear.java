package com.hunterbuddy.modules;

import com.hunterbuddy.HunterBuddyAddon;
import meteordevelopment.meteorclient.systems.modules.Module;

/**
 * Compile-time compatibility placeholder for an optional HunterBuddy module that the
 * SpawnerFarm-only port does not ship.
 *
 * <p>It is never registered with Meteor, so {@code Modules.get().get(AutoFlyingRegear.class)}
 * returns {@code null} and SpawnerDetector's original "module not installed" guards stay
 * intact. Registering it later is enough to re-enable the hand-off.</p>
 */
public class AutoFlyingRegear extends Module {
    public AutoFlyingRegear() {
        super(HunterBuddyAddon.SPAWNER_FARM, "spawner-farm-compat-regear", "Compatibility placeholder (never registered).");
    }

    public boolean isRunning() { return false; }

    public boolean wantsRegear() { return false; }
}
