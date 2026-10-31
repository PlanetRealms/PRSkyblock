package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.skyblock.planet.data.PlanetData;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

@NotNullByDefault
public record LeaderboardLoadContext(@Unmodifiable List<PlanetData> planets) {
    public LeaderboardLoadContext {
        planets = List.copyOf(planets);
    }
}
