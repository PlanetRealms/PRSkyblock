package com.planetrealms.skyblock.planet.upgrade;

import com.planetrealms.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.fishing.PlanetFishingTimeUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.spawner.amount.PlanetSpawnerAmountUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.spawner.time.PlanetSpawnerTimeUpgradeConfig;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record PlanetUpgradesConfig(
        PlanetMemberLimitUpgradeConfig memberLimitUpgrades,
        PlanetBankLimitUpgradeConfig bankLimitUpgrades,
        PlanetCropsGrowthUpgradeConfig cropsGrowthUpgrades,
        PlanetGeneratorCooldownUpgradeConfig generatorCooldownUpgrades,
        PlanetSpawnerTimeUpgradeConfig spawnerTimeUpgrades,
        PlanetFishingTimeUpgradeConfig fishingTimeUpgrades,
        PlanetSpawnerAmountUpgradeConfig spawnerAmountUpgrades
) {
}
