package gg.mylittleplanet.skyblock.planet.upgrade;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
@RequiredArgsConstructor
public abstract class PlanetUpgradeConfig<T> {
    private final @NotNull Map<@NotNull Integer, @NotNull T> upgrades;

    public int getMaxUpgrade() {
        return upgrades.size();
    }
}
