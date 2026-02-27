package gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.time;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class PlanetSpawnerTimeUpgradeConfig extends PlanetUpgradeConfig<PlanetSpawnerTimeUpgrade> {
    private final float defaultCooldownMultiplier;

    public PlanetSpawnerTimeUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetSpawnerTimeUpgrade> m, float defaultCooldownMultiplier) {
        super(m);
        this.defaultCooldownMultiplier = defaultCooldownMultiplier;
    }
}
