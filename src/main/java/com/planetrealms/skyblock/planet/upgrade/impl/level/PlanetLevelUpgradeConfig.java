package com.planetrealms.skyblock.planet.upgrade.impl.level;

import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradeConfig;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public final class PlanetLevelUpgradeConfig extends PlanetUpgradeConfig<PlanetLevelUpgrade> {
    public PlanetLevelUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetLevelUpgrade> m) {
        super(m);
    }
}
