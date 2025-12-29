package gg.mylittleplanet.skyblock.planet.upgrade;

import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.fishing.PlanetFishingTimeUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.amount.PlanetSpawnerAmountUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.time.PlanetSpawnerTimeUpgradeConfig;
import org.jetbrains.annotations.NotNull;

public record PlanetUpgradesConfig(
        @NotNull PlanetLevelUpgradeConfig levelUpgrades,
        @NotNull PlanetMemberLimitUpgradeConfig memberLimitUpgrades,
        @NotNull PlanetBankLimitUpgradeConfig bankLimitUpgrades,
        @NotNull PlanetCropsGrowthUpgradeConfig cropsGrowthUpgrades,
        @NotNull PlanetGeneratorCooldownUpgradeConfig generatorCooldownUpgrades,
        @NotNull PlanetSpawnerTimeUpgradeConfig spawnerTimeUpgrades,
        @NotNull PlanetFishingTimeUpgradeConfig fishingTimeUpgrades,
        @NotNull PlanetSpawnerAmountUpgradeConfig spawnerAmountUpgrades
        ) {
}
