package gg.mylittleplanet.skyblock.planet.upgrade;

import gg.mylittleplanet.skyblock.planet.upgrade.bank.PlanetBankLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.member.PlanetMemberLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.size.PlanetSizeUpgradeConfig;
import org.jetbrains.annotations.NotNull;

public record PlanetUpgradesConfig(
        @NotNull String guiTitle,
        @NotNull PlanetSizeUpgradeConfig sizeUpgrades,
        @NotNull PlanetMemberLimitUpgradeConfig memberLimitUpgrades,
        @NotNull PlanetBankLimitUpgradeConfig bankLimitUpgrades
) {
}
