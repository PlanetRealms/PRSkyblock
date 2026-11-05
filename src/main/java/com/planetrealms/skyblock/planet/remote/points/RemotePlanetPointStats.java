package com.planetrealms.skyblock.planet.remote.points;

import com.planetrealms.skyblock.planet.points.source.PointStats;
import com.planetrealms.skyblock.planet.points.source.player.PlayerPointStats;

import java.util.Map;

/** Detached per-subtype counters and player contributions. */
public record RemotePlanetPointStats(float points, int count, Map<String, Float> pointsFromSources) {
    public RemotePlanetPointStats {
        pointsFromSources = Map.copyOf(pointsFromSources);
    }

    public static RemotePlanetPointStats of(PointStats stats) {
        return new RemotePlanetPointStats(
                stats.getPoints(),
                stats.getCount(),
                stats instanceof PlayerPointStats playerStats
                        ? playerStats.getPointsFromSources()
                        : Map.of()
        );
    }

    public float getPoints() { return points; }
    public int getCount() { return count; }
    public Map<String, Float> getPointsFromSources() { return pointsFromSources; }
}
