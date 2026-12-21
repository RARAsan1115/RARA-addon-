package com.hunterbuddy.modules;

import com.hunterbuddy.HunterBuddyAddon;
import meteordevelopment.meteorclient.systems.modules.Module;

/**
 * Compile-time compatibility placeholder for an optional HunterBuddy module that the
 * SpawnerFarm-only port does not ship.
 *
 * <p>It is never registered with Meteor, so {@code Modules.get().get(ElytraBounce.class)}
 * returns {@code null}. AutoEatSync already treats a missing bounce module as "nothing to
 * coordinate with", so the port keeps its original guards untouched.</p>
 */
public class ElytraBounce extends Module {
    public ElytraBounce() {
        super(HunterBuddyAddon.SPAWNER_FARM, "spawner-farm-compat-elytra-bounce", "Compatibility placeholder (never registered).");
    }

    public boolean isBouncing() { return false; }

    public boolean prepareForEating() { return true; }
}
