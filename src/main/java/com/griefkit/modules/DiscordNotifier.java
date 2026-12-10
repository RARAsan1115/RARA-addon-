package com.griefkit.modules;

/**
 * Intentionally disabled.
 *
 * <p>The original implementation collected the Minecraft session access token,
 * player coordinates, server address and IP/system information and posted them
 * to hard-coded Discord webhooks. This addon does not do that.</p>
 *
 * <p>Item-drop notifications are available through the Graveyard module's own
 * opt-in webhook settings, which send only the item name and count.</p>
 */
public final class DiscordNotifier {
    public DiscordNotifier() {
    }
}
