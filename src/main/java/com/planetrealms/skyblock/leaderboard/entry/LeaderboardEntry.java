package com.planetrealms.skyblock.leaderboard.entry;

import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

// I can't use the remote wrappers because the references here use projections
@Getter
@AllArgsConstructor
@NotNullByDefault
public class LeaderboardEntry {
    private final UUID uniqueId;
    private final double value;

    public static LeaderboardEntry forPlayerEconomy(PRPlayer player, PREconomyType economyType) {
        return new LeaderboardEntry(
                player.getPlayerId(),
                player.getCurrency(economyType)
        );
    }

    public static LeaderboardEntry forPlayerPlaytime(PRPlayer player) {
        return new LeaderboardEntry(player.getPlayerId(), player.getTotalPlayTimeMillis());
    }
}
