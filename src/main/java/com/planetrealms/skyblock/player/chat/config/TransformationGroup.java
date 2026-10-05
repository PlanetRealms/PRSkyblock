package com.planetrealms.skyblock.player.chat.config;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public record TransformationGroup(@NotNull String name,
                                  @Nullable String permission,
                                  @NotNull Map<@NotNull String, @NotNull String> mappings
) {
}
