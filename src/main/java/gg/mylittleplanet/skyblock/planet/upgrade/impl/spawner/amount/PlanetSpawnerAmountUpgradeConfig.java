package gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.amount;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class PlanetSpawnerAmountUpgradeConfig extends PlanetUpgradeConfig<PlanetSpawnerAmountUpgrade> {
    private final int defaultMaxSpawners;

    public PlanetSpawnerAmountUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetSpawnerAmountUpgrade> m, int defaultMaxSpawners) {
        super(m);
        this.defaultMaxSpawners = defaultMaxSpawners;
    }
}
