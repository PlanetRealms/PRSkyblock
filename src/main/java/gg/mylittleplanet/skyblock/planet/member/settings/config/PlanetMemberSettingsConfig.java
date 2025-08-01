package gg.mylittleplanet.skyblock.planet.member.settings.config;

import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingState;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record PlanetMemberSettingsConfig(
        int priority,
        @NotNull Map<@NotNull String, @NotNull PlanetSettingState> states
) {
}