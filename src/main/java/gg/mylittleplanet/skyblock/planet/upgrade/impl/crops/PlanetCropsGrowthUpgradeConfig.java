package gg.mylittleplanet.skyblock.planet.upgrade.impl.crops;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;


@Getter
public class PlanetCropsGrowthUpgradeConfig extends PlanetUpgradeConfig<PlanetCropsGrowthUpgrade> {
    private final int defaultTickSpeed;
    private final float defaultGrowthMultiplier;

    public PlanetCropsGrowthUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetCropsGrowthUpgrade> m, 
                                          int defaultTickSpeed, 
                                          float defaultGrowthMultiplier) {
        super(m);
        this.defaultTickSpeed = defaultTickSpeed;
        this.defaultGrowthMultiplier = defaultGrowthMultiplier;
    }
}
