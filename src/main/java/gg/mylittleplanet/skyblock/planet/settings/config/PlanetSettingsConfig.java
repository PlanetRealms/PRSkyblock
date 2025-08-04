package gg.mylittleplanet.skyblock.planet.settings.config;

import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record PlanetSettingsConfig(
        int priority,
        @NotNull Map<@NotNull String, @NotNull PlanetSettingState> states
) {
}