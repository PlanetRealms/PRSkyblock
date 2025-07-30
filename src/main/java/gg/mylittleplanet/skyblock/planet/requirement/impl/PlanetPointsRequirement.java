package gg.mylittleplanet.skyblock.planet.requirement.impl;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.points.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.requirement.PlanetRequirement;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PlanetPointsRequirement extends PlanetRequirement {
    private final @NotNull PlanetPointsSource source;
    private final int points;

    public PlanetPointsRequirement(@NotNull String metDescription,
                                   @NotNull String notMetDescription,
                                   @NotNull List<@NotNull String> notMetActions,
                                   @NotNull PlanetPointsSource source,
                                   int points) {
        super(metDescription, notMetDescription, notMetActions);
        this.source = source;
        this.points = points;
    }

    @Override
    public boolean isMet(@NotNull PlanetInstance object) {
        return object.getPlanetData().getPlanetPoints(source) >= points;
    }
}
