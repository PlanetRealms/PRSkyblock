package gg.mylittleplanet.skyblock.planet.upgrade.impl.bank;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class PlanetBankLimitUpgradeConfig extends PlanetUpgradeConfig<PlanetBankLimitUpgrade> {
    private final int defaultBankLimit;
}
