package gg.mylittleplanet.skyblock.planet.bin;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Represents the configuration for the planet's bin.
 */
@Getter
@RequiredArgsConstructor
public final class PlanetBinConfig {
    private final float yLevel;
    private final int itemExpiryMillis;
}
