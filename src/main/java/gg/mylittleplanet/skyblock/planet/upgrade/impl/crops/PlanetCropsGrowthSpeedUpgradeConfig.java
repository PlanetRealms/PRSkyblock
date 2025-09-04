package gg.mylittleplanet.skyblock.planet.upgrade.impl.crops;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;


@Getter
@RequiredArgsConstructor
public class PlanetCropsGrowthSpeedUpgradeConfig extends PlanetUpgradeConfig<PlanetCropsGrowthSpeedUpgrade> {
    private final int defaultTickSpeed;
    private final float defaultGrowthMultiplier;
}
