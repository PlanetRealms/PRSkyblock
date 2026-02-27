package gg.mylittleplanet.skyblock.planet.upgrade;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import oshi.annotation.concurrent.Immutable;

import java.util.Map;

@Getter
public abstract class PlanetUpgradeConfig<T> {
    @Immutable
    private final @NotNull Map<@NotNull Integer, @NotNull T> upgrades;
    private final int maxUpgrade;

    public PlanetUpgradeConfig(@NotNull Map<@NotNull Integer, @NotNull T> m) {
        this.upgrades = Map.copyOf(m); // immutable copy
        this.maxUpgrade = upgrades.keySet().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);
    }

    @Nullable
    public T get(int level) {
        return upgrades.get(level);
    }
}