package gg.mylittleplanet.skyblock.player.config;

import org.jetbrains.annotations.NotNull;

public record PlayerConnectionConfigData(@NotNull String joinMessage,
                                         @NotNull String quitMessage,
                                         @NotNull String permission) {
}
