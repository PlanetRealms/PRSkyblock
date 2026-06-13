package com.planetrealms.skyblock.planet.member.settings.config;

import com.planetrealms.skyblock.planet.settings.config.PlanetSettingState;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record PlanetMemberSettingsConfig(
        int priority,
        @NotNull Map<@NotNull String, @NotNull PlanetSettingState> states
) {
}