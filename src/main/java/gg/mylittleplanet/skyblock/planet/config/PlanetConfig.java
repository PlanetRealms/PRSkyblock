package gg.mylittleplanet.skyblock.planet.config;

import gg.mylittleplanet.skyblock.planet.bin.PlanetBinConfig;
import gg.mylittleplanet.skyblock.planet.config.level.PlanetLevelConfig;
import gg.mylittleplanet.skyblock.planet.crops.data.CropData;
import gg.mylittleplanet.skyblock.planet.points.config.PlanetPointPurchaseConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfig;
import org.bukkit.Material;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Represents the configuration for each planet template
 */
public record PlanetConfig(
        @NotNull BoundingBox defaultBoundingBox,
        int defaultOreGeneratorSlots,
        @NotNull PlanetPointPurchaseConfig pointPurchases,
        @NotNull PlanetBinConfig bin,
        @NotNull PlanetUpgradesConfig upgrades,
        @NotNull Map<@NotNull Material, @NotNull CropData> crops,
        @NotNull PlanetLevelConfig levelConfig
) {
}
