package gg.mylittleplanet.skyblock.planet.upgrade.size;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public final class PlanetSizeUpgradeConfig extends PlanetUpgradeConfig<PlanetSizeUpgrade> {

    public PlanetSizeUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetSizeUpgrade> upgrades) {
        super(upgrades);
    }
}
