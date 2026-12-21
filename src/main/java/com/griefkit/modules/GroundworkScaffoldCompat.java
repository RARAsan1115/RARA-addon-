package com.griefkit.modules;

import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.movement.Scaffold;
import net.minecraft.nbt.NbtCompound;

/**
 * Minimal Scaffold instance used only to keep Meteor's own player mixins
 * working after {@code scaffold} is replaced by Groundwork.
 *
 * <p>Meteor's mixins call {@code Modules.get().get(Scaffold.class)} directly,
 * so removing the built-in Scaffold module from the module map would otherwise
 * crash with a NullPointerException. This stand-in is never registered, never
 * ticked and never configurable; it simply disables the built-in sneaking and
 * jump overrides so Groundwork has full control.
 */
public final class GroundworkScaffoldCompat extends Scaffold {
    public static final GroundworkScaffoldCompat INSTANCE = new GroundworkScaffoldCompat();

    private GroundworkScaffoldCompat() {
        super();
    }

    @Override
    public boolean scaffolding() {
        return false;
    }

    @Override
    public boolean towering() {
        return false;
    }

    @Override
    public boolean isActive() {
        return false;
    }

    @Override
    public NbtCompound toTag() {
        return null;
    }

    @Override
    public Module fromTag(NbtCompound tag) {
        return this;
    }
}
