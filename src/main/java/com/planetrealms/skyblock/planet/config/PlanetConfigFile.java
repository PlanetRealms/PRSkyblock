package com.planetrealms.skyblock.planet.config;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.planet.bin.PlanetBinConfig;
import com.planetrealms.skyblock.planet.crops.data.CropData;
import com.planetrealms.skyblock.planet.points.config.PlanetPointPurchaseConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionsConfig;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesConfig;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * File representation of planet_config.json, excluding the separately exported regionsConfig.
 */
public record PlanetConfigFile(
        @NotNull LocationData defaultSpawnLocation,
        int defaultOreGeneratorSlots,
        int visitorLimit,
        @NotNull PlanetPointPurchaseConfig pointPurchases,
        @NotNull PlanetBinConfig binConfig,
        @NotNull PlanetUpgradesConfig upgrades,
        @NotNull Map<@NotNull Material, @NotNull CropData> crops,
        @NotNull NamespacedKey borderItemModel
) {
    public @NotNull PlanetConfig withRegions(@NotNull PlanetRegionsConfig regions) {
        return new PlanetConfig(
                this.defaultSpawnLocation,
                regions,
                this.defaultOreGeneratorSlots,
                this.visitorLimit,
                this.pointPurchases,
                this.binConfig,
                this.upgrades,
                this.crops,
                this.borderItemModel
        );
    }
}
