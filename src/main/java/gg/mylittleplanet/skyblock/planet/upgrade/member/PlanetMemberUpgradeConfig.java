package gg.mylittleplanet.skyblock.planet.upgrade.member;

import org.jetbrains.annotations.NotNull;

import java.util.Map;


public record PlanetMemberUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull PlanetMemberSizeUpgrade> upgrades) {
    public int getMaxUpgrade() {
        return upgrades.size();
    }
}
