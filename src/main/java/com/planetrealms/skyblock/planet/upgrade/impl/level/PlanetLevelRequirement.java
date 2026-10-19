package com.planetrealms.skyblock.planet.upgrade.impl.level;

import com.planetrealms.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNull;

/** A region requirement and the optional progress milestone announcement. */
public record PlanetLevelRequirement(@NotNull ActionRequirement requirement,
                                     @NotNull String thresholdMessage) {
}
