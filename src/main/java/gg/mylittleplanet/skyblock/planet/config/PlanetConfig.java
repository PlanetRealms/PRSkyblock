package gg.mylittleplanet.skyblock.planet.config;

import gg.mylittleplanet.skyblock.planet.bank.config.PlanetBankGUIConfig;
import gg.mylittleplanet.skyblock.planet.bin.PlanetBinConfig;
import gg.mylittleplanet.skyblock.planet.crops.CropData;
import gg.mylittleplanet.skyblock.planet.member.gui.PlanetMembersGUIConfig;
import gg.mylittleplanet.skyblock.planet.member.settings.config.PlanetMemberSettingsGUIConfig;
import gg.mylittleplanet.skyblock.planet.settings.config.PlanetSettingsGUIConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfig;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Represents the configuration for each planet template
 */
public record PlanetConfig(
        int voidYLevel,
        int defaultOreGeneratorSlots,
        @NotNull PlanetBinConfig bin,
        @NotNull PlanetUpgradesConfig upgrades,
        @NotNull PlanetMembersGUIConfig membersGUI,
        @NotNull PlanetMemberSettingsGUIConfig memberSettingsGUI,
        @NotNull PlanetSettingsGUIConfig planetSettingsGUI,
        @NotNull PlanetBankGUIConfig bankGUI,
        @NotNull Map<@NotNull Material, @NotNull CropData> crops
) {
}
