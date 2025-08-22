package gg.mylittleplanet.skyblock.player.leaderboard;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record PlayerLeaderboardEntry(@NotNull UUID playerId,
                                     @NotNull String playerName,
                                     long amount) {

    public static @NotNull PlayerLeaderboardEntry from(@NotNull MLPPlayer player, @NotNull MLPEconomyType economyType) {
        return new PlayerLeaderboardEntry(
                player.getPlayerId(),
                player.getPlayerName(),
                economyType.getBalance(player.getPlayerId()));
    }
}
