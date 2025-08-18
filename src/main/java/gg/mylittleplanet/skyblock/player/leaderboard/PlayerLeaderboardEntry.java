package gg.mylittleplanet.skyblock.player.leaderboard;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record PlayerLeaderboardEntry(@NotNull UUID playerId,
                                     @NotNull String playerName,
                                     long amount) {
}
