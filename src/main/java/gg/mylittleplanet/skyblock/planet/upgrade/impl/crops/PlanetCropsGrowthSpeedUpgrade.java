package gg.mylittleplanet.skyblock.planet.upgrade.impl.crops;

import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record PlanetCropsGrowthSpeedUpgrade(int tickSpeed,
                                            float growthMultiplier,
                                            @NotNull ConfigItemBuilder itemBuilder,
                                            @NotNull List<@NotNull ActionRequirement> requirements,
                                            @NotNull List<@NotNull String> actionsForInitiator,
                                            @NotNull List<@NotNull String> actionsForMembers
) {
}
