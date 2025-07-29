package gg.mylittleplanet.skyblock.planet.requirement.impl;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.requirement.PlanetRequirement;
import org.jetbrains.annotations.NotNull;

public class PlanetPointsRequirement extends PlanetRequirement {
    private final int points;

    public PlanetPointsRequirement(@NotNull String metDescription, @NotNull String notMetDescription, int points) {
        super(metDescription, notMetDescription);
        this.points = points;
    }

    @Override
    public boolean isMet(@NotNull PlanetInstance object) {
        return object.getPlanetData().getPlanetPoints() >= points;
    }
}
