package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNull;

/** A region requirement and the optional progress milestone announcement. */
public record PlanetRegionRequirement(@NotNull ActionRequirement requirement,
                                      @NotNull String thresholdMessage) {
}
