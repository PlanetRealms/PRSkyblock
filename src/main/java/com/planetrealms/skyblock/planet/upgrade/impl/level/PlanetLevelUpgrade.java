package com.planetrealms.skyblock.planet.upgrade.impl.level;

import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * Restored level-upgrade UI / reward configuration, now attached to a region.
 * The region's columns and unlock graph (not this class) define the border.
 */
public record PlanetLevelUpgrade(
        @NotNull String name,
        @NotNull Map<PlanetLevelUpgradeStatus, ConfigItemBuilder> statusItems,
        @NotNull List<PlanetLevelRequirement> requirements,
        int[] progressRequirements,
        float[] progressIntervals,
        @NotNull List<String> actionsForInitiator,
        @NotNull List<String> actionsForMembers
) {
    public PlanetLevelUpgrade {
        statusItems = Map.copyOf(statusItems);
        requirements = List.copyOf(requirements);
        progressRequirements = progressRequirements.clone();
        progressIntervals = progressIntervals.clone();
        actionsForInitiator = List.copyOf(actionsForInitiator);
        actionsForMembers = List.copyOf(actionsForMembers);
    }
}
