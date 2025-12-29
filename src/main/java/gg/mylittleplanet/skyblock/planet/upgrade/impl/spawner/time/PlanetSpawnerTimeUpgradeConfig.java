package gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.time;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PlanetSpawnerTimeUpgradeConfig extends PlanetUpgradeConfig<PlanetSpawnerTimeUpgrade> {
    private final float defaultCooldownMultiplier;
}
