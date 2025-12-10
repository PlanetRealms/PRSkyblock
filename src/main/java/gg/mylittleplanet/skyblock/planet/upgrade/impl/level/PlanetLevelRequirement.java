package gg.mylittleplanet.skyblock.planet.upgrade.impl.level;

import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNull;

/**
 * This is just a wrapper record so we can have a message alongside a requirement, without having weird workarounds.
 */
public record PlanetLevelRequirement(@NotNull ActionRequirement requirement,
                                     @NotNull String thresholdMessage) {
}
