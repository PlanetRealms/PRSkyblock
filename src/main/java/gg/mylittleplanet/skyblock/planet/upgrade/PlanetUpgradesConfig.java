package gg.mylittleplanet.skyblock.planet.upgrade;

import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.fishing.PlanetFishingTimeUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.PlanetSpawnerTimeUpgradeConfig;
import org.jetbrains.annotations.NotNull;

public record PlanetUpgradesConfig(
        @NotNull PlanetSizeUpgradeConfig sizeUpgrades,
        @NotNull PlanetMemberLimitUpgradeConfig memberLimitUpgrades,
        @NotNull PlanetBankLimitUpgradeConfig bankLimitUpgrades,
        @NotNull PlanetCropsGrowthUpgradeConfig cropsGrowthUpgrades,
        @NotNull PlanetGeneratorCooldownUpgradeConfig generatorCooldownUpgrades,
        @NotNull PlanetSpawnerTimeUpgradeConfig spawnerTimeUpgrades,
        @NotNull PlanetFishingTimeUpgradeConfig fishingTimeUpgrades
) {
}
