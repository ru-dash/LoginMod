package dev.cookielogin.mixin;

import net.minecraft.client.Minecraft;
import dev.cookielogin.MinecraftExtension;
import net.minecraft.client.main.GameConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Captures the game's {@link GameConfig} so session services can be rebuilt on account swap.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin implements MinecraftExtension {
    @Unique
    private GameConfig cookie$capturedConfig;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void cookie$captureConfig(GameConfig config, CallbackInfo ci) {
        this.cookie$capturedConfig = config;
    }

    @Override
    public GameConfig cookie$gameConfig() {
        return this.cookie$capturedConfig;
    }
}
