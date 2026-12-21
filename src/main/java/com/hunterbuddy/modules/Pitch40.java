package com.hunterbuddy.modules;

import com.hunterbuddy.HunterBuddyAddon;
import meteordevelopment.meteorclient.systems.modules.Module;

/**
 * Compile-time compatibility placeholder for an optional HunterBuddy module that the
 * SpawnerFarm-only port does not ship.
 *
 * <p>It is never registered with Meteor, so {@code Modules.get().get(Pitch40.class)}
 * returns {@code null} and SpawnerDetector's original "module not installed" guards stay
 * intact. Registering it later is enough to re-enable the hand-off.</p>
 */
public class Pitch40 extends Module {
    public Pitch40() {
        super(HunterBuddyAddon.SPAWNER_FARM, "spawner-farm-compat-pitch40", "Compatibility placeholder (never registered).");
    }
}
