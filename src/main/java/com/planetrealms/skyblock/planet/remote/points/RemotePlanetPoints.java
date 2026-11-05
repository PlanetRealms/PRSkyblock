package com.planetrealms.skyblock.planet.remote.points;

import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Immutable planet point totals and per-source statistics. No read mutates the source. */
public record RemotePlanetPoints(
        float totalPoints,
        float bonusPoints,
        Map<PlanetPointsSourceType, RemotePlanetPointSource> sources
) {
    public RemotePlanetPoints {
        sources = Map.copyOf(sources);
    }

    public static RemotePlanetPoints of(PlanetPoints points) {
        final Map<PlanetPointsSourceType, RemotePlanetPointSource> snapshots = new HashMap<>();
        points.getSourcesSnapshot().forEach((type, source) ->
                snapshots.put(type, RemotePlanetPointSource.of(source))
        );
        return new RemotePlanetPoints(points.getTotalPoints(), points.getBonusPoints(), snapshots);
    }

    public float getTotalPoints() { return totalPoints; }
    public float getBonusPoints() { return bonusPoints; }

    public RemotePlanetPointSource getSource(PlanetPointsSourceType type) {
        return sources.getOrDefault(type, RemotePlanetPointSource.EMPTY);
    }

    public Map<UUID, Float> getPlayerContributions(Set<UUID> members, @Nullable PlanetSkillType skillType) {
        final Map<UUID, Float> contributions = new HashMap<>();
        final var selected = skillType == null
                ? sources.values()
                : List.of(getSource(skillType.getSourceType()));

        for (RemotePlanetPointSource source : selected)
            for (RemotePlanetPointStats stats : source.statsMap().values())
                stats.pointsFromSources().forEach((playerId, value) -> {
                    final UUID id = UUID.fromString(playerId);
                    if (members.contains(id))
                        contributions.merge(id, value, Float::sum);
                });

        return Map.copyOf(contributions);
    }
}
