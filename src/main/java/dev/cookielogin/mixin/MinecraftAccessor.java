package dev.cookielogin.mixin;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.FriendsService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.client.telemetry.ClientTelemetryManager;
import net.minecraft.server.Services;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.concurrent.CompletableFuture;

/**
 * Mixin accessor for swapping the logged-in session inside {@link Minecraft}.
 * Field set is for Minecraft 26.2. Adapted from the reference project.
 */
@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    @Accessor("services")
    @Mutable
    void cookie$services(Services services);

    @Accessor("user")
    @Mutable
    void cookie$user(User user);

    @Accessor("profileFuture")
    @Mutable
    void cookie$profileFuture(CompletableFuture<ProfileResult> future);

    @Accessor("userApiService")
    @Mutable
    void cookie$userApiService(UserApiService service);

    @Accessor("userPropertiesFuture")
    @Mutable
    void cookie$userPropertiesFuture(CompletableFuture<UserApiService.UserProperties> future);

    @Accessor("remoteFriendListUpdateHandler")
    RemoteFriendListUpdateHandler cookie$remoteFriendListUpdateHandler();

    @Accessor("remoteFriendListUpdateHandler")
    @Mutable
    void cookie$remoteFriendListUpdateHandler(RemoteFriendListUpdateHandler friendList);

    @Accessor("playerSocialManager")
    @Mutable
    void cookie$playerSocialManager(PlayerSocialManager manager);

    @Accessor("telemetryManager")
    @Mutable
    void cookie$telemetryManager(ClientTelemetryManager manager);

    @Accessor("profileKeyPairManager")
    @Mutable
    void cookie$profileKeyPairManager(ProfileKeyPairManager manager);

    @Accessor("reportingContext")
    @Mutable
    void cookie$reportingContext(ReportingContext context);

    @Invoker("createUserApiService")
    static UserApiService cookie$createUserApiService(YggdrasilAuthenticationService service, GameConfig config) {
        throw new AssertionError();
    }
}
