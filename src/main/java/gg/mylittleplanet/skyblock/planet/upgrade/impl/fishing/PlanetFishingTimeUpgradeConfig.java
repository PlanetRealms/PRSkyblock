package gg.mylittleplanet.skyblock.planet.upgrade.impl.fishing;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class PlanetFishingTimeUpgradeConfig extends PlanetUpgradeConfig<PlanetFishingTimeUpgrade> {
    private final int defaultMinWaitTicks;
    private final int defaultMaxWaitTicks;

    public PlanetFishingTimeUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetFishingTimeUpgrade> m, 
                                          int defaultMinWaitTicks, 
                                          int defaultMaxWaitTicks) {
        super(m);
        this.defaultMinWaitTicks = defaultMinWaitTicks;
        this.defaultMaxWaitTicks = defaultMaxWaitTicks;
    }
}
