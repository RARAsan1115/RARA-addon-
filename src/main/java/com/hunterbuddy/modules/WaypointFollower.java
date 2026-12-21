package com.hunterbuddy.modules;

import com.hunterbuddy.HunterBuddyAddon;
import meteordevelopment.meteorclient.systems.modules.Module;

/**
 * Compile-time compatibility placeholder for an optional HunterBuddy module that the
 * SpawnerFarm-only port does not ship.
 *
 * <p>It is never registered with Meteor, so {@code Modules.get().get(WaypointFollower.class)}
 * returns {@code null} and SpawnerDetector's original "module not installed" guards stay
 * intact. Registering it later is enough to re-enable the hand-off.</p>
 */
public class WaypointFollower extends Module {
    public WaypointFollower() {
        super(HunterBuddyAddon.SPAWNER_FARM, "spawner-farm-compat-waypoint-follower", "Compatibility placeholder (never registered).");
    }

    public boolean isManagingPitch40() { return false; }

    public boolean isManagingRocketFly() { return false; }

    public void setAreaLoaderSteering(boolean steering) {}

    public void releaseAreaLoaderSteering() {}
}
