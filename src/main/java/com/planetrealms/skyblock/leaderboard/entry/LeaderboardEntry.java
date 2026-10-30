package com.planetrealms.skyblock.leaderboard.entry;

import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

// I can't use the remote wrappers because the references here use projections
@Getter
@AllArgsConstructor
@NotNullByDefault
public class LeaderboardEntry implements Cloneable {
    private final UUID uniqueId;
    private double value;

    public static LeaderboardEntry forPlayerEconomy(PRPlayer player, PREconomyType economyType) {
        return new LeaderboardEntry(
                player.getPlayerId(),
                player.getCurrency(economyType)
        );
    }

    public static LeaderboardEntry forPlayerEconomy(RemotePlayerData playerData, PREconomyType economyType) {
        return new LeaderboardEntry(
                playerData.getPlayerId(),
                playerData.getBalance(economyType)
        );
    }

    public static LeaderboardEntry forPlayerPlaytime(PRPlayer player) {
        return new LeaderboardEntry(player.getPlayerId(), player.getTotalPlayTimeMillis());
    }

    public static LeaderboardEntry forPlayerPlaytime(RemotePlayerData player) {
        return new LeaderboardEntry(player.getPlayerId(), player.getTotalPlayTimeMillis());
    }

    public static LeaderboardEntry forCustomLeaderboard(PRPlayer player, String leaderboardType) {
        return new LeaderboardEntry(
                player.getPlayerId(),
                player.getCustomLeaderboardValue(leaderboardType)
        );
    }

    public static LeaderboardEntry forCustomLeaderboard(RemotePlayerData playerData, String leaderboardType) {
        return new LeaderboardEntry(
                playerData.getPlayerId(),
                playerData.getCustomLeaderboardValue(leaderboardType)
        );
    }

    public LeaderboardEntry clone(double newValue) {
        final LeaderboardEntry clone = this.clone();
        clone.value = newValue;

        return clone;
    }

    @SneakyThrows
    @Override
    public LeaderboardEntry clone() {
        final LeaderboardEntry clone = (LeaderboardEntry) super.clone();
        clone.value = this.value;

        return clone;
    }
}
