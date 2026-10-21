package com.planetrealms.skyblock.planet.config;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.planet.bin.PlanetBinConfig;
import com.planetrealms.skyblock.planet.crops.data.CropData;
import com.planetrealms.skyblock.planet.points.config.PlanetPointPurchaseConfig;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesConfig;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import com.planetrealms.skyblock.planet.region.PlanetRegionsConfig;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Represents the configuration for each planet template
 */
public record PlanetConfig(
        @NotNull LocationData defaultSpawnLocation,
        @NotNull PlanetRegionsConfig regionsConfig,
        int defaultOreGeneratorSlots,
        int visitorLimit,
        @NotNull PlanetPointPurchaseConfig pointPurchaseConfig,
        @NotNull PlanetBinConfig binConfig,
        @NotNull PlanetUpgradesConfig upgrades,
        @NotNull Map<@NotNull Material, @NotNull CropData> crops,
        @NotNull NamespacedKey borderItemModel
) {
}
