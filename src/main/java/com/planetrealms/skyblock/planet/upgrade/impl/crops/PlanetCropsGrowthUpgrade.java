package com.planetrealms.skyblock.planet.upgrade.impl.crops;

import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record PlanetCropsGrowthUpgrade(int tickSpeed,
                                       float growthMultiplier,
                                       @NotNull ConfigItemBuilder itemBuilder,
                                       @NotNull List<@NotNull ActionRequirement> requirements,
                                       @NotNull List<@NotNull String> actionsForInitiator,
                                       @NotNull List<@NotNull String> actionsForMembers
) {
}
