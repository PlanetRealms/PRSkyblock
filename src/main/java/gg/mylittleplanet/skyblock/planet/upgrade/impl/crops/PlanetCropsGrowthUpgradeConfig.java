package gg.mylittleplanet.skyblock.planet.upgrade.impl.crops;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;


@Getter
@RequiredArgsConstructor
public class PlanetCropsGrowthUpgradeConfig extends PlanetUpgradeConfig<PlanetCropsGrowthUpgrade> {
    private final int defaultTickSpeed;
    private final float defaultGrowthMultiplier;
}
