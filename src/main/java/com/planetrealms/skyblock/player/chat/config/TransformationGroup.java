package com.planetrealms.skyblock.player.chat.config;

import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record TransformationGroup(@NotNull String name,
                                  @NotNull String permission,
                                  @NotNull Map<@NotNull String, @NotNull String> mappings
) {
}
