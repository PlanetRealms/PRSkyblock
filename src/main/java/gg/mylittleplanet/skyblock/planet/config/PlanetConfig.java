package gg.mylittleplanet.skyblock.planet.config;

import gg.mylittleplanet.skyblock.planet.bank.config.PlanetBankGUIConfig;
import gg.mylittleplanet.skyblock.planet.bin.PlanetBinConfig;
import gg.mylittleplanet.skyblock.planet.member.gui.PlanetMembersGUIConfig;
import gg.mylittleplanet.skyblock.planet.member.settings.config.PlanetMemberSettingsGUIConfig;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingsGUIConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.config.PlanetSizeUpgradeConfig;
import org.jetbrains.annotations.NotNull;

/**
 * Represents the configuration for each planet template
 */
public record PlanetConfig(
        int voidYLevel,
        @NotNull PlanetBinConfig bin,
        @NotNull PlanetSizeUpgradeConfig sizeUpgrades,
        @NotNull PlanetMembersGUIConfig membersGUI,
        @NotNull PlanetMemberSettingsGUIConfig memberSettingsGUI,
        @NotNull PlanetSettingsGUIConfig planetSettingsGUI,
        @NotNull PlanetBankGUIConfig bankGUI
) {
}
