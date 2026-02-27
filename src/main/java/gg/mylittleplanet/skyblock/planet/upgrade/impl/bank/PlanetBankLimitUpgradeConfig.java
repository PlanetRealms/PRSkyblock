package gg.mylittleplanet.skyblock.planet.upgrade.impl.bank;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class PlanetBankLimitUpgradeConfig extends PlanetUpgradeConfig<PlanetBankLimitUpgrade> {
    private final int defaultBankLimit;

    public PlanetBankLimitUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetBankLimitUpgrade> m, int defaultBankLimit) {
        super(m);
        this.defaultBankLimit = defaultBankLimit;
    }
}
