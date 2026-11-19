package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;

/**
 * A region requirement and the optional progress milestone announcement.
 */
@NotNullByDefault
public record PlanetRegionRequirement(ActionRequirement requirement,
                                      String thresholdMessage,
                                      List<String> progressActions
) {
    public PlanetRegionRequirement {
        progressActions = List.copyOf(progressActions);
    }

    public PlanetRegionRequirement(ActionRequirement requirement, String thresholdMessage) {
        this(requirement, thresholdMessage, List.of());
    }
}
