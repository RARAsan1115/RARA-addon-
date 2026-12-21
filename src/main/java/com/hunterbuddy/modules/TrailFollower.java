package com.hunterbuddy.modules;

import com.hunterbuddy.HunterBuddyAddon;
import meteordevelopment.meteorclient.systems.modules.Module;

/**
 * Compile-time compatibility placeholder for an optional HunterBuddy module that the
 * SpawnerFarm-only port does not ship.
 *
 * <p>It is never registered with Meteor, so {@code Modules.get().get(TrailFollower.class)}
 * returns {@code null} and SpawnerDetector's original "module not installed" guards stay
 * intact. Registering it later is enough to re-enable the hand-off.</p>
 */
public class TrailFollower extends Module {
    public TrailFollower() {
        super(HunterBuddyAddon.SPAWNER_FARM, "spawner-farm-compat-trail-follower", "Compatibility placeholder (never registered).");
    }

    /** Never reached: an unregistered module is never handed to SpawnerDetector as {@code fm}. */
    public float headingYaw() { return 0.0f; }
}
