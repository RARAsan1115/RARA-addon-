/*
 * Decompiled with CFR 0.152.
 */
package com.griefkit.utils;

import java.util.AbstractSet;
import java.util.EnumSet;

public final class DetonovaSupplyAlerts {
    private final EnumSet<Alert> warned = EnumSet.noneOf(Alert.class);
    private boolean hasSeenCharges;

    public EnumSet<Alert> update(int tnt, int charges, double flintPercent, int tntThreshold, int chargeThreshold, int durabilityThreshold) {
        EnumSet<Alert> current = EnumSet.noneOf(Alert.class);
        if (tnt <= tntThreshold) {
            current.add(Alert.TNT);
        }
        if (charges > 0) {
            this.hasSeenCharges = true;
        }
        if (this.hasSeenCharges && charges <= chargeThreshold) {
            current.add(Alert.FireCharges);
        }
        if (flintPercent >= 0.0 && flintPercent <= (double)durabilityThreshold) {
            current.add(Alert.FlintDurability);
        }
        EnumSet<Alert> newlyLow = current.clone();
        newlyLow.removeAll(this.warned);
        this.warned.clear();
        this.warned.addAll(current);
        return newlyLow;
    }

    public void reset() {
        this.warned.clear();
        this.hasSeenCharges = false;
    }

    public static enum Alert {
        TNT,
        FireCharges,
        FlintDurability;

    }
}

