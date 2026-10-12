package com.planetrealms.skyblock.planet.config;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.planet.bin.PlanetBinConfig;
import com.planetrealms.skyblock.planet.crops.data.CropData;
import com.planetrealms.skyblock.planet.points.config.PlanetPointPurchaseConfig;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesConfig;
import org.bukkit.Material;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.region.PlanetRegions;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Represents the configuration for each planet template
 */
public record PlanetConfig(
        @NotNull LocationData defaultSpawnLocation,
        @NotNull PlanetBorder defaultBorder,
        PlanetRegions regions,
        int defaultOreGeneratorSlots,
        int visitorLimit,
        @NotNull PlanetPointPurchaseConfig pointPurchases,
        @NotNull PlanetBinConfig bin,
        @NotNull PlanetUpgradesConfig upgrades,
        @NotNull Map<@NotNull Material, @NotNull CropData> crops
) {
}
