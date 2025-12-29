package gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.amount;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PlanetSpawnerAmountUpgradeConfig extends PlanetUpgradeConfig<PlanetSpawnerAmountUpgrade> {
    private final int defaultMaxSpawners;
}
