package com.planetrealms.skyblock.leaderboard.entry;

import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

// I can't use the remote wrappers because the references here use projections
@Getter
@AllArgsConstructor
public class LeaderboardEntry implements Cloneable {
    private final @NotNull UUID uniqueId;
    private double value;

    public static @NotNull LeaderboardEntry forPlayerEconomy(@NotNull PRPlayer player, @NotNull PREconomyType economyType) {
        return new LeaderboardEntry(
                player.getPlayerId(),
                player.getCurrency(economyType)
        );
    }

    public static @NotNull LeaderboardEntry forPlayerEconomy(@NotNull RemotePlayerData playerData, @NotNull PREconomyType economyType) {
        return new LeaderboardEntry(
                playerData.getPlayerId(),
                playerData.getBalance(economyType)
        );
    }

    public static @NotNull LeaderboardEntry forPlayerPlaytime(@NotNull PRPlayer player) {
        return new LeaderboardEntry(player.getPlayerId(), player.getTotalPlayTimeMillis());
    }

    public static @NotNull LeaderboardEntry forPlayerPlaytime(@NotNull RemotePlayerData player) {
        return new LeaderboardEntry(player.getPlayerId(), player.getTotalPlayTimeMillis());
    }

    public static @NotNull LeaderboardEntry forCustomLeaderboard(@NotNull PRPlayer player, @NotNull String leaderboardType) {
        return new LeaderboardEntry(
                player.getPlayerId(),
                player.getCustomLeaderboardValue(leaderboardType)
        );
    }

    public static @NotNull LeaderboardEntry forCustomLeaderboard(@NotNull RemotePlayerData playerData, @NotNull String leaderboardType) {
        return new LeaderboardEntry(
                playerData.getPlayerId(),
                playerData.getCustomLeaderboardValue(leaderboardType)
        );
    }

    public @NotNull LeaderboardEntry clone(double newValue) {
        final LeaderboardEntry clone = this.clone();
        clone.value = newValue;

        return clone;
    }

    @SneakyThrows
    @Override
    public @NotNull LeaderboardEntry clone() {
        final LeaderboardEntry clone = (LeaderboardEntry) super.clone();
        clone.value = this.value;

        return clone;
    }
}
