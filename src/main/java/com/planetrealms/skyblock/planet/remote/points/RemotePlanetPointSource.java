package com.planetrealms.skyblock.planet.remote.points;

import com.planetrealms.skyblock.planet.points.source.AbstractPlanetPointsSource;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSource;
import com.planetrealms.skyblock.planet.points.source.PointStats;

import java.util.HashMap;
import java.util.Map;

/** Immutable point source snapshot, including immutable statistics per subtype. */
public record RemotePlanetPointSource(double totalPoints, int totalCount, Map<String, RemotePlanetPointStats> statsMap) {
    public static final RemotePlanetPointSource EMPTY = new RemotePlanetPointSource(0, 0, Map.of());

    public RemotePlanetPointSource {
        statsMap = Map.copyOf(statsMap);
    }

    public static RemotePlanetPointSource of(PlanetPointsSource<?> source) {
        if (!(source instanceof AbstractPlanetPointsSource<?, ?, ?> statsSource))
            return new RemotePlanetPointSource(source.getTotalPoints(), 0, Map.of());

        final Map<String, RemotePlanetPointStats> stats = new HashMap<>();
        statsSource.getStatsMap().forEach((key, value) -> {
            if (key instanceof String subtype && value instanceof PointStats pointStats)
                stats.put(subtype, RemotePlanetPointStats.of(pointStats));
        });
        return new RemotePlanetPointSource(source.getTotalPoints(), statsSource.getTotalCount(), stats);
    }

    public double getTotalPoints() { return totalPoints; }
    public int getTotalCount() { return totalCount; }
    public Map<String, RemotePlanetPointStats> getStatsMap() { return statsMap; }

    public RemotePlanetPointStats getStatForKey(String subtype) {
        return statsMap.getOrDefault(subtype, new RemotePlanetPointStats(0, 0, Map.of()));
    }
}
