package com.planetrealms.skyblock.planet.settings.config;

import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;

@NotNullByDefault
public record PlanetSettingsConfig(
        int[] slots,
        Map<String, PlanetSettingState> states
) {
}
