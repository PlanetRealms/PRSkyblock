package com.planetrealms.skyblock.planet.upgrade.impl.level;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * Represents a single upgrade for a planet.
 * Each upgrade unlocks the configured region border without generating terrain
 */
public record PlanetLevelUpgrade(@NotNull PlanetBorder border,
                                 @NotNull Map<@NotNull PlanetLevelUpgradeStatus, @NotNull ConfigItemBuilder> statusItems,
                                 @NotNull List<@NotNull PlanetLevelRequirement> requirements,
                                 int @NotNull [] progressRequirements,
                                 float @NotNull [] progressIntervals,
                                 @NotNull List<@NotNull String> actionsForInitiator,
                                 @NotNull List<@NotNull String> actionsForMembers
) {
}
