/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.Camera
 *  net.minecraft.util.math.Vec3d
 */
package com.griefkit.utils;

import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;

public final class MinecraftCompatCamera {
    private MinecraftCompatCamera() {
    }

    public static Vec3d position(Camera camera) {
        return camera.getCameraPos();
    }
}

