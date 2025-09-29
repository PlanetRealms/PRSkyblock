package gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PlanetSpawnerTimeReductionUpgradeConfig extends PlanetUpgradeConfig<PlanetSpawnerTimeReductionUpgrade> {
    private final float defaultCooldownMultiplier;
}
