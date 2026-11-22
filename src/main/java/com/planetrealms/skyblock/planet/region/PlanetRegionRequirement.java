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
        String id,
        ActionRequirement requirement,
        @Unmodifiable List<String> progressActions
) {
    public PlanetRegionRequirement(ActionRequirement requirement, List<String> progressActions) {
        this("", requirement, progressActions);
    }

    public PlanetRegionRequirement {
        if (!id.isEmpty() && !id.matches("[a-z][a-z0-9_.-]{0,79}"))
            throw new IllegalArgumentException("Invalid requirement ID: " + id);
        progressActions = List.copyOf(progressActions);
    }
}
