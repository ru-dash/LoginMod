package dev.cookielogin;

import dev.cookielogin.cookie.CookieAuth;
import dev.cookielogin.cookie.CookieAuthException;
import dev.cookielogin.cookie.CookieParser;
import dev.cookielogin.screen.CookieErrorScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * Reads a {@code cookies.txt} placed in the Minecraft game directory and logs into that
 * account at startup without needing a restart.
 *
 * <p>The login runs on {@link ClientLifecycleEvents#CLIENT_STARTED}, synchronously on the
 * client thread, so the session is swapped <b>before</b> the game loop runs — this is what
 * makes it work with headless / Quick Play launches (e.g. {@code --quickPlayMultiplayer}),
 * which never show a title screen and connect immediately using the current session.
 *
 * <p>Supported cookie formats (auto-detected):
 * <ul>
 *     <li>Netscape cookie export containing the {@code login.live.com} auth cookies</li>
 *     <li>A semicolon-separated cookie header string</li>
 *     <li>A Localts / MSA refresh token ({@code M.C...})</li>
 * </ul>
 */
public final class CookieLoginMod implements ClientModInitializer {
    public static final String COOKIE_FILE_NAME = "cookies.txt";
    private static final Logger LOGGER = LoggerFactory.getLogger("CookieLogin");

    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(CookieLoginMod::attemptLogin);
    }

    private static void attemptLogin(Minecraft minecraft) {
        File cookieFile = new File(minecraft.gameDirectory, COOKIE_FILE_NAME);
        if (!cookieFile.isFile()) {
            LOGGER.info("[CookieLogin] No {} found in game directory ({}), skipping auto-login.",
                    COOKIE_FILE_NAME, minecraft.gameDirectory.getAbsolutePath());
            return;
        }

        LOGGER.info("[CookieLogin] Found {}, logging in before the game starts...", cookieFile.getAbsolutePath());
        try {
            CookieParser.ParsedCookies parsed = CookieParser.fromPath(cookieFile.getAbsolutePath());
            CookieAuth.MinecraftProfile profile = CookieAuth.authenticate(parsed);
            LoginData data = LoginData.ofDashless(profile.name, profile.uuid, profile.token);
            LOGGER.info("[CookieLogin] Authenticated as {} ({}). Applying session...", data.name(), data.uuid());
            // Synchronous: we are already on the client thread and must finish before Quick Play connects.
            SessionApplier.applyBlocking(minecraft, data);
            LOGGER.info("[CookieLogin] Logged in as {}.", data.name());
        } catch (Throwable t) {
            LOGGER.error("[CookieLogin] Cookie login failed; continuing with the launcher account.", t);
            String detail = describe(t);
            minecraft.gui.setScreen(CookieErrorScreen.create(minecraft, minecraft.gui.screen(), detail));
        }
    }

    private static String describe(Throwable t) {
        Throwable root = t;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String msg = root.getMessage();
        if (root instanceof CookieAuthException && msg != null) {
            return msg;
        }
        if (msg == null || msg.isBlank()) {
            return root.getClass().getSimpleName();
        }
        return msg;
    }
}
