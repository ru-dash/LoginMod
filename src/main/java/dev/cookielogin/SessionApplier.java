package dev.cookielogin;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.FriendsService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import dev.cookielogin.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportEnvironment;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.telemetry.ClientTelemetryManager;
import net.minecraft.server.Services;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Swaps the currently logged-in account of a running {@link Minecraft} client without
 * restarting the game. This rebuilds all session-bound services (Minecraft 26.2 field set).
 * Adapted from the reference In-Game Account Switcher / Account-Switcher-with-Cookies project.
 */
public final class SessionApplier {
    private SessionApplier() {
    }

    /**
     * Builds the new session and flushes it, all on the <b>calling thread</b>. This must be
     * called on the Minecraft client (render) thread and only while not connected to a world.
     * It is used at startup so the swap completes before Quick Play connects to a server.
     *
     * @param minecraft Minecraft instance (caller must be on its thread)
     * @param data      Account data
     */
    public static void applyBlocking(Minecraft minecraft, LoginData data) {
        ensureNotInWorld(minecraft);
        Session session = build(minecraft, data);
        flush(minecraft, session);
    }

    /**
     * Async variant: builds off-thread, then flushes on the main thread. Do not use while the
     * caller is itself blocking the main thread (it would deadlock on {@link Minecraft#execute}).
     *
     * @param minecraft Minecraft instance
     * @param data      Account data
     * @return Future completing once the swap has been flushed
     */
    public static CompletableFuture<Void> apply(Minecraft minecraft, LoginData data) {
        try {
            ensureNotInWorld(minecraft);
        } catch (RuntimeException e) {
            return CompletableFuture.failedFuture(e);
        }
        return CompletableFuture.supplyAsync(() -> build(minecraft, data))
                .thenCompose(session -> {
                    CompletableFuture<Void> done = new CompletableFuture<>();
                    minecraft.execute(() -> {
                        try {
                            flush(minecraft, session);
                            done.complete(null);
                        } catch (Throwable t) {
                            done.completeExceptionally(t);
                        }
                    });
                    return done;
                });
    }

    private static void ensureNotInWorld(Minecraft minecraft) {
        if (minecraft.player != null || minecraft.level != null || minecraft.getConnection() != null
                || minecraft.getSingleplayerServer() != null) {
            throw new IllegalStateException("Cannot change accounts while in a world.");
        }
    }

    /** Builds all session-bound services. Safe to run off the main thread. */
    private static Session build(Minecraft minecraft, LoginData data) {
        boolean online = data.online();
        User user = new User(data.name(), data.uuid(), data.token(), Optional.empty(), Optional.empty());

        YggdrasilAuthenticationService service = online
                ? new YggdrasilAuthenticationService(minecraft.getProxy())
                : YggdrasilAuthenticationService.createOffline(minecraft.getProxy());
        Services services = Services.create(service, minecraft.gameDirectory);
        CompletableFuture<ProfileResult> profile = CompletableFuture.completedFuture(
                online ? services.sessionService().fetchProfile(data.uuid(), true) : null);

        GameConfig originalConfig = ((MinecraftExtension) minecraft).cookie$gameConfig();
        GameConfig config = new GameConfig(
                new GameConfig.UserData(user, minecraft.getProxy()),
                originalConfig.display, originalConfig.location, originalConfig.game, originalConfig.quickPlay);

        UserApiService apiService = online
                ? MinecraftAccessor.cookie$createUserApiService(service, config)
                : UserApiService.OFFLINE;

        UserApiService.UserProperties properties;
        try {
            properties = apiService.fetchProperties();
        } catch (Throwable ignored) {
            properties = UserApiService.OFFLINE_PROPERTIES;
        }
        CompletableFuture<UserApiService.UserProperties> propertiesFuture = CompletableFuture.completedFuture(properties);

        FriendsService friends = service.createFriendsService(data.token());
        RemoteFriendListUpdateHandler friendList = new RemoteFriendListUpdateHandler(friends, minecraft);
        PlayerSocialManager social = new PlayerSocialManager(minecraft, apiService, friends, friendList);
        ClientTelemetryManager telemetry = new ClientTelemetryManager(minecraft, apiService, user);
        ProfileKeyPairManager keyPair = ProfileKeyPairManager.create(apiService, user, minecraft.gameDirectory.toPath());
        ReportingContext reporting = ReportingContext.create(ReportEnvironment.local(), apiService);

        return new Session(user, services, profile, apiService, propertiesFuture, friendList, social, telemetry, keyPair, reporting);
    }

    /** Flushes the built session into Minecraft's fields. Must run on the main thread. */
    private static void flush(Minecraft minecraft, Session s) {
        MinecraftAccessor accessor = (MinecraftAccessor) minecraft;
        accessor.cookie$services(s.services);
        accessor.cookie$user(s.user);
        accessor.cookie$profileFuture(s.profile);
        accessor.cookie$userApiService(s.apiService);
        accessor.cookie$userPropertiesFuture(s.propertiesFuture);
        accessor.cookie$playerSocialManager(s.social);

        RemoteFriendListUpdateHandler old = accessor.cookie$remoteFriendListUpdateHandler();
        if (old != null) {
            old.close();
        }
        accessor.cookie$remoteFriendListUpdateHandler(s.friendList);
        if (s.social.isFriendListEnabled()) {
            s.friendList.start();
        }

        accessor.cookie$telemetryManager(s.telemetry);
        accessor.cookie$profileKeyPairManager(s.keyPair);
        accessor.cookie$reportingContext(s.reporting);
        minecraft.updateTitle();
    }

    /** Immutable bundle of the freshly built session services. */
    private record Session(User user, Services services, CompletableFuture<ProfileResult> profile,
                           UserApiService apiService, CompletableFuture<UserApiService.UserProperties> propertiesFuture,
                           RemoteFriendListUpdateHandler friendList, PlayerSocialManager social,
                           ClientTelemetryManager telemetry, ProfileKeyPairManager keyPair, ReportingContext reporting) {
    }
}
