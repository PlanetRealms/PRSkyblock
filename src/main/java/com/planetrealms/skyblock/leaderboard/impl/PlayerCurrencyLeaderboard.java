package com.planetrealms.skyblock.leaderboard.impl;

import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardLoadContext;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@RequiredArgsConstructor
public class PlayerCurrencyLeaderboard extends AbstractLeaderboard {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final @NotNull PREconomyType economyType;

    @Override
    public @NotNull String getLeaderboardName() {
        return "PLAYER_" + this.economyType.name();
    }

    @Override
    public void loadAction(LeaderboardLoadContext context) {
        for (PRPlayer player : this.playerManager.getPlayerLeaderboardSync()) {
            final LeaderboardEntry entry = LeaderboardEntry.forPlayerEconomy(player, this.economyType);
            this.addEntry(entry);
        }
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (prPlayer == null) return null;

        return LeaderboardEntry.forPlayerEconomy(prPlayer, this.economyType);
    }

    public static @NotNull LeaderboardType getLeaderboardFromCurrency(@NotNull PREconomyType economyType) {
        return switch (economyType) {
            case MONEY -> LeaderboardType.PLAYER_MONEY;
        };
    }
}
