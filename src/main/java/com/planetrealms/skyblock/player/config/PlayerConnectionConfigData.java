package com.planetrealms.skyblock.player.config;

import org.jetbrains.annotations.NotNull;

public record PlayerConnectionConfigData(@NotNull String joinMessage,
                                         @NotNull String quitMessage,
                                         @NotNull String permission) {
}
