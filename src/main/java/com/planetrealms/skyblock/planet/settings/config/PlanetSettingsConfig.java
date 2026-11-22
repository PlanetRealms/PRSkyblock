package com.planetrealms.skyblock.planet.settings.config;

import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;
import java.util.Objects;

@NotNullByDefault
public record PlanetSettingsConfig(
        int[] slots,
        Map<String, PlanetSettingState> states
) {

    public PlanetSettingsConfig {
        Objects.requireNonNull(slots, "slots is required");
    }
}
