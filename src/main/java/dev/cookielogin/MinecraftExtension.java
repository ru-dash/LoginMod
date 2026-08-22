package dev.cookielogin;

import net.minecraft.client.main.GameConfig;

/**
 * Exposes the original {@link GameConfig} captured from the {@link net.minecraft.client.Minecraft}
 * constructor, needed to rebuild session services on account swap.
 */
public interface MinecraftExtension {
    GameConfig cookie$gameConfig();
}
