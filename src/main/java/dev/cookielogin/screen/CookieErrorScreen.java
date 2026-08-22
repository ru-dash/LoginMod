package dev.cookielogin.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Builds the screen shown when startup cookie login fails. Uses vanilla
 * {@link AlertScreen} (title + message + button) so it works with the 26.2 GUI
 * render pipeline without custom rendering.
 */
public final class CookieErrorScreen {
    private CookieErrorScreen() {
    }

    /**
     * @param minecraft Client instance
     * @param parent    Screen to return to when the user dismisses the alert
     * @param detail    Human-readable failure reason
     * @return An alert screen describing the failure
     */
    public static Screen create(Minecraft minecraft, Screen parent, String detail) {
        Component title = Component.literal("Cookie Login Failed");
        Component message = Component.literal(
                "Automatic cookie login failed:\n\n"
                        + (detail == null || detail.isBlank() ? "Unknown error." : detail)
                        + "\n\nMinecraft has started with your normal launcher account.");
        return new AlertScreen(() -> minecraft.gui.setScreen(parent), title, message);
    }
}
