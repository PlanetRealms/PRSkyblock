package com.planetrealms.skyblock.planet.settings.config;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public record PlanetSettingsConfig(
        int priority,
        @Nullable Integer slot,
        @NotNull Map<@NotNull String, @NotNull PlanetSettingState> states
) {
}
