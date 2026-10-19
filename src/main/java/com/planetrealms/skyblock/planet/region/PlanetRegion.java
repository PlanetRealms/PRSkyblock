package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.Set;

/** One immutable region, its outgoing progression links and unlock requirements. */
public record PlanetRegion(
        @NotNull PlanetBorder border,
        @Unmodifiable @NotNull Set<String> unlocks,
        @Unmodifiable @NotNull List<@NotNull ActionRequirement> requirements,
        @Nullable PlanetLevelUpgrade levelUpgrade
) {
    public PlanetRegion(@NotNull PlanetBorder border, @NotNull Set<String> unlocks,
                        @NotNull List<ActionRequirement> requirements) {
        this(border, unlocks, requirements, null);
    }

    public PlanetRegion {
        unlocks = Set.copyOf(unlocks);
        requirements = List.copyOf(requirements);
    }
}
