package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

@NotNullByDefault
public record LeaderboardLoadContext(@Unmodifiable List<PlanetData> planets,
                                     @Unmodifiable List<PRPlayer> players) {
    public LeaderboardLoadContext {
        planets = List.copyOf(planets);
        players = List.copyOf(players);
    }
}
