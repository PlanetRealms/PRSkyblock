package com.planetrealms.skyblock.planet.config;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.planet.bin.PlanetBinConfig;
import com.planetrealms.skyblock.planet.crops.data.CropData;
import com.planetrealms.skyblock.planet.points.config.PlanetPointPurchaseConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionsConfig;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesConfig;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;

/**
 * Represents the configuration for each planet template
 */
@NotNullByDefault
public record PlanetConfig(
        LocationData defaultSpawnLocation,
        int defaultOreGeneratorSlots,
        int visitorLimit,
        PlanetPointPurchaseConfig pointPurchaseConfig,
        PlanetBinConfig binConfig,
        PlanetUpgradesConfig upgradesConfig,
        Map<Material, CropData> crops,
        NamespacedKey borderItemModel,
        PlanetRegionsConfig regionsConfig
) {
}
