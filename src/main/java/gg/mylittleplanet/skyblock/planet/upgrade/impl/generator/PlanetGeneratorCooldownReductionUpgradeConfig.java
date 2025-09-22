package gg.mylittleplanet.skyblock.planet.upgrade.impl.generator;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;


@Getter
@RequiredArgsConstructor
public class PlanetGeneratorCooldownReductionUpgradeConfig extends PlanetUpgradeConfig<PlanetGeneratorCooldownReductionUpgrade> {
    private final float defaultCooldownMultiplier;
}
