package gg.mylittleplanet.skyblock.planet.upgrade.impl.member;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;


@Getter
@RequiredArgsConstructor
public class PlanetMemberLimitUpgradeConfig extends PlanetUpgradeConfig<PlanetMemberLimitUpgrade> {
    private final int defaultMemberSize;
}
