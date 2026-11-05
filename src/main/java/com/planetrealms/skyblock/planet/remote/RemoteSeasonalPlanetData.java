package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.skyblock.planet.remote.points.RemotePlanetPoints;
import com.planetrealms.skyblock.planet.season.SeasonalPlanetData;
import org.jetbrains.annotations.NotNull;

/** Immutable copy of seasonal planet points. */
public record RemoteSeasonalPlanetData(RemotePlanetPoints points) {
    public static @NotNull RemoteSeasonalPlanetData of(@NotNull SeasonalPlanetData data) {
        return new RemoteSeasonalPlanetData(RemotePlanetPoints.of(data.getPoints()));
    }

    public RemotePlanetPoints getPoints() { return points; }
}
