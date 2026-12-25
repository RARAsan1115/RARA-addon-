package com.griefkit.modules;

/**
 * Ported from Stardust's "Title Screen Tweaks" config feature.
 *
 * <p>Provides the green splash text, splash text rotation and the 2b2t direct
 * connect button. It is no longer registered as a Meteor module: the tweaks run
 * in the background all the time and are not shown in the GUI. The mixins
 * consult {@link #INSTANCE}.</p>
 */
public final class TitleScreenTweaks {
    public static final TitleScreenTweaks INSTANCE = new TitleScreenTweaks();

    private TitleScreenTweaks() {}

    /** Called once at addon start-up; everything is always on. */
    public void applyDefaults() {
        // Nothing to toggle: the tweaks are permanently enabled in the background.
    }

    public boolean greenSplashText() {
        return true;
    }

    public boolean rotateSplashText() {
        return true;
    }

    public boolean directConnectButton() {
        return true;
    }
}
