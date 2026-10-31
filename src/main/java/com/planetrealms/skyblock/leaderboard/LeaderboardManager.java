package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardManager extends DataMapManager<String, AbstractLeaderboard> {

    private static final long REFRESH_INTERVAL_TICKS = 20L * 30L;

    public void loadAction() {
        for (LeaderboardType type : LeaderboardType.values())
            this.add(type.name(), type.getLeaderboard());

        this.reloadRankings();
        INSTANCE.getTaskScheduler().schedule(
                Tasks.timerAsync(INSTANCE, REFRESH_INTERVAL_TICKS, REFRESH_INTERVAL_TICKS, _ -> this.refresh())
        );
    }

    public void reload() {
        this.reloadRankings();
        INSTANCE.getLeaderboardHologramConfigManager().reload(false);
        INSTANCE.getLeaderboardHologramManager().reload(false);
    }

    private void refresh() {
        this.reloadRankings();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ ->
                INSTANCE.getLeaderboardHologramManager().refresh()
        ));
    }

    private synchronized void reloadRankings() {
        if (Bukkit.isPrimaryThread())
            throw new IllegalStateException("Leaderboard database refresh must run off the main thread");

        final LeaderboardLoadContext context = new LeaderboardLoadContext(
                INSTANCE.getPlanetDataManager().getPlanetLeaderboardSync(),
                INSTANCE.getPlayerManager().getLeaderboardPlayersSync()
        );
        this.getValues().forEach(leaderboard -> leaderboard.reload(context));
    }
}
