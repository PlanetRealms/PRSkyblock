package gg.mylittleplanet.skyblock.requirement.planet.impl;

import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Getter
public class RemotePlanetPointsRequirement extends RemotePlanetRequirement {
    private final @NotNull PlanetPointsSourceType source;
    private final int points;

    public RemotePlanetPointsRequirement(@NotNull String metDescription,
                                         @NotNull String notMetDescription,
                                         @NotNull List<@NotNull String> notMetActions,
                                         @NotNull PlanetPointsSourceType source,
                                         int points) {
        super(metDescription, notMetDescription, notMetActions);
        this.source = source;
        this.points = points;
    }

    @Override
    public boolean isMet(@NotNull RemotePlanetRequirementContext context) {
        final int currentPoints = context.getRemotePlanetData().getPoints().getPointsForSource(source);
        return currentPoints >= points;
    }
}
