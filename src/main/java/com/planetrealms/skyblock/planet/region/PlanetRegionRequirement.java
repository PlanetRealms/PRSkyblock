package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * A region requirement and the optional progress milestone announcement.
 */
@NotNullByDefault
public record PlanetRegionRequirement(ActionRequirement requirement,
                                      String thresholdMessage
) {
}
