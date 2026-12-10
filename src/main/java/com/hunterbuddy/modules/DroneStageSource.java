package com.hunterbuddy.modules;

import com.hunterbuddy.render.DroneClimbDetector;
import com.hunterbuddy.render.DroneScene;
import com.hunterbuddy.render.DroneStage;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Adapts the drone camera to the base camera scene.
 *
 * <p>The original implementation followed the HunterBuddy auto-farm state that
 * lived inside {@code SpawnerDetector}. That module has been removed from this
 * addon, so the drone always runs in its normal cruise scene.</p>
 */
public final class DroneStageSource {
    private final DroneClimbDetector climbDetector = new DroneClimbDetector();

    public void reset() {
        climbDetector.reset();
    }

    public boolean running() {
        return false;
    }

    public DroneStage read(World world, LivingEntity player, Vec3d focus, double dt, float tickProgress, boolean combatEnabled) {
        boolean climbing = climbDetector.update(world, player, focus, DroneScene.CRUISE, dt);
        return new DroneStage(DroneScene.CRUISE, List.of(), null, false, climbing);
    }
}
