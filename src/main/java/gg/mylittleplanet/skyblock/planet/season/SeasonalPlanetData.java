package gg.mylittleplanet.skyblock.planet.season;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import org.jetbrains.annotations.NotNull;

@Entity
public record SeasonalPlanetData(
        @NotNull PlanetPoints points
) {
}
