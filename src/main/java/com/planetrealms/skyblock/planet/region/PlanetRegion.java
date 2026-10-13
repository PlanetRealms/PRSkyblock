package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.Set;

/** One immutable region, its outgoing progression links and unlock requirements. */
public record PlanetRegion(
        @NotNull PlanetBorder border,
        @Unmodifiable @NotNull Set<String> unlocks,
        @Unmodifiable @NotNull List<@NotNull ActionRequirement> requirements
) {
    public PlanetRegion {
        unlocks = Set.copyOf(unlocks);
        requirements = List.copyOf(requirements);
    }
}
