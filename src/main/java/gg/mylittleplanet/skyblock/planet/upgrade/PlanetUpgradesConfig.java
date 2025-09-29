package gg.mylittleplanet.skyblock.planet.upgrade;

import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthSpeedUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownReductionUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.PlanetSpawnerTimeReductionUpgradeConfig;
import org.jetbrains.annotations.NotNull;

public record PlanetUpgradesConfig(
        @NotNull PlanetSizeUpgradeConfig sizeUpgrades,
        @NotNull PlanetMemberLimitUpgradeConfig memberLimitUpgrades,
        @NotNull PlanetBankLimitUpgradeConfig bankLimitUpgrades,
        @NotNull PlanetCropsGrowthSpeedUpgradeConfig cropsGrowthSpeedUpgrades,
        @NotNull PlanetGeneratorCooldownReductionUpgradeConfig generatorCooldownReductionUpgrades,
        @NotNull PlanetSpawnerTimeReductionUpgradeConfig spawnerTimeReductionUpgrades
        ) {
}
