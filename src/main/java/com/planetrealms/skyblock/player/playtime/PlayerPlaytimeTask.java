package com.planetrealms.skyblock.player.playtime;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PlayerPlaytimeTask extends AbstractTask {
    private final PRPlayerManager playerManager;
    private final PRSkyblock plugin;

    public PlayerPlaytimeTask(@NotNull PRSkyblock plugin) {
        super(plugin);
        this.plugin = plugin;
        this.playerManager = plugin.getPlayerManager();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .timeUnit(CustomTimeUnit.SECONDS)
                .interval(1L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            final PRPlayer prPlayer = playerManager.getFromCache(onlinePlayer.getUniqueId());
            if (prPlayer == null) continue;

            final long previous = prPlayer.getTotalPlayTimeMillis();
            final long current = previous + 1000L;
            prPlayer.setTotalPlayTimeMillis(current);

            // Keep the global ranking reasonably fresh without sending a remote update every second.
            if (previous / 60_000L == current / 60_000L) continue;

            final AbstractLeaderboard leaderboard = plugin.getLeaderboardManager()
                    .getLeaderboard(LeaderboardType.PLAYER_PLAYTIME.name());
            if (leaderboard != null)
                leaderboard.modifyEntry(new LeaderboardEntry(prPlayer.getPlayerId(), previous), current);

            this.plugin.getTaskScheduler().schedule(Tasks.sync(this.plugin, ctx -> prPlayer.postRemoteChange()));
        }
    }
}
