package gg.mylittleplanet.skyblock.planet.upgrade.impl.generator;

import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;


@Getter
public class PlanetGeneratorCooldownUpgradeConfig extends PlanetUpgradeConfig<PlanetGeneratorCooldownUpgrade> {
    private final float defaultCooldownMultiplier;

    public PlanetGeneratorCooldownUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetGeneratorCooldownUpgrade> m, float defaultCooldownMultiplier) {
        super(m);
        this.defaultCooldownMultiplier = defaultCooldownMultiplier;
    }
}
