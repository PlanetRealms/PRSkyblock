package gg.mylittleplanet.skyblock.planet.upgrade.size;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Represents the configuration for the planet's bin.
 */
@Getter
@RequiredArgsConstructor
public final class PlanetSizeUpgradeConfig {
    private final @NotNull Map<@NotNull Integer, @NotNull PlanetSizeUpgrade> upgrades;

    /**
     * Returns the maximum size of the planet based on the size upgrades.
     *
     * @return the maximum size of the planet
     */
    public int getMaxUpgrade() {
        return upgrades.size();
    }
}
