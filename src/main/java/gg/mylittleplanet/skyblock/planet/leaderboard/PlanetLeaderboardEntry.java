package gg.mylittleplanet.skyblock.planet.leaderboard;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record PlanetLeaderboardEntry(@NotNull UUID planetId,
                                     @NotNull String owner,
                                     int planetPoints) {
}
