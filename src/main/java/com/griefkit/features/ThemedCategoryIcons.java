package com.griefkit.features;

import com.griefkit.GriefKit;
import com.griefkit.mixin.CategoryAccessor;
//? if >=1.21.9 {
import com.hunterbuddy.HunterBuddyAddon;
//?}
import meteordevelopment.meteorclient.events.game.OpenScreenEvent;
import meteordevelopment.meteorclient.gui.screens.ModulesScreen;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Ported from Stardust's "Themed Category Icons" feature.
 *
 * <p>Gives the addon's custom category a random themed icon and rerolls it every
 * 30 minutes when the modules screen is opened. Stardust's player-head icons
 * are omitted because their component NBT differs between 1.21.1 and 1.21.11.</p>
 */
public final class ThemedCategoryIcons {
    private static final long ROTATE_INTERVAL_MS = 30L * 60L * 1000L;

    private static final ItemStack[] ICONS = {
        Items.CAKE.getDefaultStack(),
        Items.SPAWNER.getDefaultStack(),
        Items.BEDROCK.getDefaultStack(),
        Items.GOAT_HORN.getDefaultStack(),
        Items.HONEYCOMB.getDefaultStack(),
        Items.LODESTONE.getDefaultStack(),
        Items.DRAGON_EGG.getDefaultStack(),
        Items.FILLED_MAP.getDefaultStack(),
        Items.PINK_TULIP.getDefaultStack(),
        Items.TURTLE_EGG.getDefaultStack(),
        Items.NETHER_STAR.getDefaultStack(),
        Items.WITHER_ROSE.getDefaultStack(),
        Items.PINK_PETALS.getDefaultStack(),
        Items.WARPED_SIGN.getDefaultStack(),
        Items.CHERRY_SIGN.getDefaultStack(),
        Items.WIND_CHARGE.getDefaultStack(),
        Items.WRITTEN_BOOK.getDefaultStack(),
        Items.DAMAGED_ANVIL.getDefaultStack(),
        Items.CHERRY_SAPLING.getDefaultStack(),
        Items.JACK_O_LANTERN.getDefaultStack(),
        Items.KNOWLEDGE_BOOK.getDefaultStack(),
        Items.FIREWORK_ROCKET.getDefaultStack(),
        Items.TOTEM_OF_UNDYING.getDefaultStack(),
        Items.LIME_SHULKER_BOX.getDefaultStack(),
        Items.AMETHYST_CLUSTER.getDefaultStack(),
        Items.FLOWERING_AZALEA.getDefaultStack(),
        Items.PINK_SHULKER_BOX.getDefaultStack(),
        Items.GILDED_BLACKSTONE.getDefaultStack(),
        Items.OMINOUS_TRIAL_KEY.getDefaultStack(),
        Items.HEART_POTTERY_SHERD.getDefaultStack(),
        Items.LIGHT_BLUE_SHULKER_BOX.getDefaultStack(),
        Items.ENCHANTED_GOLDEN_APPLE.getDefaultStack(),
        Items.HEARTBREAK_POTTERY_SHERD.getDefaultStack(),
        Items.EYE_ARMOR_TRIM_SMITHING_TEMPLATE.getDefaultStack(),
        // Music discs
        Items.MUSIC_DISC_5.getDefaultStack(),
        Items.MUSIC_DISC_11.getDefaultStack(),
        Items.MUSIC_DISC_13.getDefaultStack(),
        Items.MUSIC_DISC_CAT.getDefaultStack(),
        Items.MUSIC_DISC_FAR.getDefaultStack(),
        Items.MUSIC_DISC_MALL.getDefaultStack(),
        Items.MUSIC_DISC_STAL.getDefaultStack(),
        Items.MUSIC_DISC_WARD.getDefaultStack(),
        Items.MUSIC_DISC_WAIT.getDefaultStack(),
        Items.MUSIC_DISC_CHIRP.getDefaultStack(),
        Items.MUSIC_DISC_STRAD.getDefaultStack(),
        Items.MUSIC_DISC_RELIC.getDefaultStack(),
        Items.MUSIC_DISC_BLOCKS.getDefaultStack(),
        Items.MUSIC_DISC_MELLOHI.getDefaultStack(),
        Items.MUSIC_DISC_PIGSTEP.getDefaultStack(),
        Items.MUSIC_DISC_CREATOR.getDefaultStack(),
        Items.MUSIC_DISC_PRECIPICE.getDefaultStack(),
        Items.MUSIC_DISC_OTHERSIDE.getDefaultStack(),
        Items.MUSIC_DISC_CREATOR_MUSIC_BOX.getDefaultStack(),
        // Doors
        Items.OAK_DOOR.getDefaultStack(),
        Items.IRON_DOOR.getDefaultStack(),
        Items.BIRCH_DOOR.getDefaultStack(),
        Items.BAMBOO_DOOR.getDefaultStack(),
        Items.CHERRY_DOOR.getDefaultStack(),
        Items.JUNGLE_DOOR.getDefaultStack(),
        Items.ACACIA_DOOR.getDefaultStack(),
        Items.SPRUCE_DOOR.getDefaultStack(),
        Items.WARPED_DOOR.getDefaultStack(),
        Items.COPPER_DOOR.getDefaultStack(),
        Items.CRIMSON_DOOR.getDefaultStack(),
        Items.MANGROVE_DOOR.getDefaultStack(),
        Items.DARK_OAK_DOOR.getDefaultStack(),
        Items.EXPOSED_COPPER_DOOR.getDefaultStack(),
        Items.OXIDIZED_COPPER_DOOR.getDefaultStack(),
        Items.WEATHERED_COPPER_DOOR.getDefaultStack()
    };

    private long lastRotation = System.currentTimeMillis();

    // Picked while the addon registers its categories.
    public static ItemStack randomIcon() {
        return ICONS[ThreadLocalRandom.current().nextInt(ICONS.length)];
    }

    // Run before RaraGuiController cancels the Meteor modules screen event.
    @EventHandler(priority = EventPriority.HIGHEST)
    private void onOpenScreen(OpenScreenEvent event) {
        if (!(event.screen instanceof ModulesScreen)) return;

        long now = System.currentTimeMillis();
        if (now - lastRotation < ROTATE_INTERVAL_MS) return;

        lastRotation = now;
        rotate();
    }

    private void rotate() {
        //? if >=1.21.9 {
        try {
            ((CategoryAccessor) HunterBuddyAddon.SPAWNER_FARM).griefkit$setIcon(randomIcon());
        } catch (Throwable t) {
            // The accessor mixin should always be present; never break the GUI if it is not.
            GriefKit.LOG.debug("Themed category icon update skipped", t);
        }
        //?}
    }
}
