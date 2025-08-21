package gg.mylittleplanet.skyblock.player.leaderboard;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.leaderboard.tasks.PlayerLeaderboardRefreshTask;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class PlayerLeaderboardManager {

    private final Multimap<MLPEconomyType, PlayerLeaderboardEntry> leaderboards = HashMultimap.create();
    public PlayerLeaderboardManager() {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(new PlayerLeaderboardRefreshTask());
    }

    public void processLeaderboards() {
        this.leaderboards.clear();

        for (MLPEconomyType economyType : MLPEconomyType.values()) {
            final Set<PlayerLeaderboardEntry> entries = new HashSet<>();
            for (MLPPlayer player : MLPSkyblock.INSTANCE.getPlayerManager().getPlayerLeaderboard(economyType)) {
                final PlayerLeaderboardEntry entry = new PlayerLeaderboardEntry(
                        player.getPlayerId(),
                        player.getPlayerName(),
                        economyType.getBalance(player.getPlayerId()));

                entries.add(entry);
            }

            this.leaderboards.putAll(economyType, entries);
        }
    }

    public @NotNull Collection<@NotNull PlayerLeaderboardEntry> getLeaderboard(@NotNull MLPEconomyType economyType) {
        return this.leaderboards.get(economyType);
    }
}
