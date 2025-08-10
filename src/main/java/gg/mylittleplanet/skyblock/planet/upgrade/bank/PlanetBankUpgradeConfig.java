package gg.mylittleplanet.skyblock.planet.upgrade.bank;

import org.jetbrains.annotations.NotNull;

import java.util.Map;


public record PlanetBankUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetBankUpgrade> upgrades) {
    public int getMaxUpgrade() {
        return upgrades.size();
    }
}
