package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * A region requirement and the optional progress milestone announcement.
 */
@NotNullByDefault
public record PlanetRegionRequirement(
        ActionRequirement requirement,
        @Unmodifiable List<String> progressActions
) {
    public PlanetRegionRequirement {
        progressActions = List.copyOf(progressActions);
    }
}
