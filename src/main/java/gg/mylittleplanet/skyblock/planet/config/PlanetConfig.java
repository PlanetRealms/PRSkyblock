package gg.mylittleplanet.skyblock.planet.config;

import gg.mylittleplanet.skyblock.planet.bank.config.PlanetBankGUIConfig;
import gg.mylittleplanet.skyblock.planet.bin.PlanetBinConfig;
import gg.mylittleplanet.skyblock.planet.member.gui.PlanetMembersGUIConfig;
import gg.mylittleplanet.skyblock.planet.member.settings.config.PlanetMemberSettingsGUIConfig;
import gg.mylittleplanet.skyblock.planet.points.config.PlanetPointPurchaseConfig;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingsGUIConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfig;
import org.jetbrains.annotations.NotNull;

/**
 * Represents the configuration for each planet template
 */
public record PlanetConfig(
        int voidYLevel,
        int defaultOreGeneratorSlots,
        @NotNull PlanetPointPurchaseConfig pointPurchases,
        @NotNull PlanetBinConfig bin,
        @NotNull PlanetUpgradesConfig upgrades,
        @NotNull PlanetMembersGUIConfig membersGUI,
        @NotNull PlanetMemberSettingsGUIConfig memberSettingsGUI,
        @NotNull PlanetSettingsGUIConfig planetSettingsGUI,
        @NotNull PlanetBankGUIConfig bankGUI
) {
}
