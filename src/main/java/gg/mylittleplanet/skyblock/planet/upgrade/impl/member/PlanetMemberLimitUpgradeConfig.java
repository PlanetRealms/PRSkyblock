package gg.mylittleplanet.skyblock.planet.upgrade.impl.member;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;


@Getter
public class PlanetMemberLimitUpgradeConfig extends PlanetUpgradeConfig<PlanetMemberLimitUpgrade> {
    private final int defaultMemberSize;

    public PlanetMemberLimitUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetMemberLimitUpgrade> m, int defaultMemberSize) {
        super(m);
        this.defaultMemberSize = defaultMemberSize;
    }
}
