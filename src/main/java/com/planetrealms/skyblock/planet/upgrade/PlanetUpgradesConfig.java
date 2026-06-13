package com.planetrealms.skyblock.planet.upgrade;

import com.planetrealms.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.fishing.PlanetFishingTimeUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.spawner.amount.PlanetSpawnerAmountUpgradeConfig;
import com.planetrealms.skyblock.planet.upgrade.impl.spawner.time.PlanetSpawnerTimeUpgradeConfig;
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
