package com.planetrealms.skyblock.leaderboard.impl.playtime;

import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardLoadContext;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class PlayerPlaytimeLeaderboard extends AbstractLeaderboard {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public String getLeaderboardName() {
        return "PLAYER_PLAYTIME";
    }

    @Override
    protected List<LeaderboardEntry> loadAction(LeaderboardLoadContext context) {
        return context.players().stream()
                .map(LeaderboardEntry::forPlayerPlaytime)
                .toList();
    }

    @Override
    public String formatValue(double value) {
        return TimeUtils.formatTime((long) value / 1000L);
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(Player player) {
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        return prPlayer == null ? null : LeaderboardEntry.forPlayerPlaytime(prPlayer);
    }
}
