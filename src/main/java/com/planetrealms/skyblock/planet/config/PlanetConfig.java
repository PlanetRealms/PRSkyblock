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
        @NotNull PlanetRegionsConfig regions,
        int defaultOreGeneratorSlots,
        int visitorLimit,
        @NotNull PlanetPointPurchaseConfig pointPurchases,
        @NotNull PlanetBinConfig bin,
        @NotNull PlanetUpgradesConfig upgrades,
        @NotNull Map<@NotNull Material, @NotNull CropData> crops,
        @NotNull String borderModel
) {
    public static final String DEFAULT_BORDER_MODEL = "planetrealms_border:boundary_shadow";

    public PlanetConfig(@NotNull LocationData defaultSpawnLocation,
                        @NotNull PlanetRegionsConfig regions, int defaultOreGeneratorSlots,
                        int visitorLimit, @NotNull PlanetPointPurchaseConfig pointPurchases,
                        @NotNull PlanetBinConfig bin, @NotNull PlanetUpgradesConfig upgrades,
                        @NotNull Map<Material, CropData> crops) {
        this(defaultSpawnLocation, regions, defaultOreGeneratorSlots, visitorLimit,
                pointPurchases, bin, upgrades, crops, DEFAULT_BORDER_MODEL);
    }

    public PlanetConfig {
        if (NamespacedKey.fromString(borderModel) == null)
            throw new IllegalArgumentException("Invalid borderModel: " + borderModel);
    }

    public @NotNull NamespacedKey borderModelKey() {
        return java.util.Objects.requireNonNull(NamespacedKey.fromString(borderModel));
    }
}
