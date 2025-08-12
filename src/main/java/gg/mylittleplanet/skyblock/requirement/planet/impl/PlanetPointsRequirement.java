package gg.mylittleplanet.skyblock.requirement.planet.impl;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.requirement.planet.PlanetRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.PlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class PlanetPointsRequirement extends PlanetRequirement {
    private final @NotNull PlanetPointsSourceType source;
    private final int points;

    public PlanetPointsRequirement(@NotNull String metDescription,
                                   @NotNull String notMetDescription,
                                   @NotNull List<@NotNull String> notMetActions,
                                   @NotNull PlanetPointsSourceType source,
                                   int points) {
        super(metDescription, notMetDescription, notMetActions);
        this.source = source;
        this.points = points;
    }

    @Override
    public boolean isMet(@NotNull PlanetRequirementContext context) {
        final int currentPoints = context.getPlanetInstance().getPlanetData().getPointsForSource(source);
        return currentPoints >= points;
    }
}
