package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

/** One immutable region, its outgoing progression links and unlock requirements. */
public record PlanetRegion(
        @NotNull PlanetBorder border,
        @NotNull Set<String> unlocks,
        @NotNull List<ActionRequirement> requirements
) {
    public PlanetRegion {
        unlocks = Set.copyOf(unlocks);
        requirements = List.copyOf(requirements);
    }
}
