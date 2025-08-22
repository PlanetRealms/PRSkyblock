package gg.mylittleplanet.skyblock.player.leaderboard;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record PlayerLeaderboardEntry(@NotNull UUID playerId,
                                     @NotNull String playerName,
                                     long amount) implements Comparable<PlayerLeaderboardEntry> {

    public static @NotNull PlayerLeaderboardEntry from(@NotNull MLPPlayer player, @NotNull MLPEconomyType economyType) {
        return new PlayerLeaderboardEntry(
                player.getPlayerId(),
                player.getPlayerName(),
                economyType.getBalance(player.getPlayerId()));
    }

    public static @NotNull PlayerLeaderboardEntry from(@NotNull RemotePlayerData playerData, @NotNull MLPEconomyType economyType) {
        return new PlayerLeaderboardEntry(
                playerData.getPlayerId(),
                playerData.getPlayerName(),
                economyType.getBalance(playerData.getPlayerId()));
    }

    @Override
    public int compareTo(@NotNull PlayerLeaderboardEntry o) {
        return Long.compare(this.amount, o.amount);
    }
}
