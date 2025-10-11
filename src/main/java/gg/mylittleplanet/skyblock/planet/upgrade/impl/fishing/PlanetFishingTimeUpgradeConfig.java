package gg.mylittleplanet.skyblock.planet.upgrade.impl.fishing;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PlanetFishingTimeUpgradeConfig extends PlanetUpgradeConfig<PlanetFishingTimeUpgrade> {
    private final int defaultMinWaitTicks;
    private final int defaultMaxWaitTicks;
}
