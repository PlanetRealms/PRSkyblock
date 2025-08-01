package gg.mylittleplanet.skyblock.planet.config;

import gg.mylittleplanet.skyblock.planet.bin.PlanetBinConfig;
import gg.mylittleplanet.skyblock.planet.member.gui.PlanetMembersGUIConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetSizeUpgradeConfig;
import org.jetbrains.annotations.NotNull;

/**
 * Represents the configuration for each planet template
 */
public record PlanetConfig(@NotNull PlanetBinConfig bin,
                           @NotNull PlanetSizeUpgradeConfig sizeUpgrades,
                           @NotNull PlanetMembersGUIConfig membersGUIConfig
) {
}
