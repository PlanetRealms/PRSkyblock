package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.commons.data.DataMapManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardManager extends DataMapManager<String, AbstractLeaderboard> {

    public void loadAction() {
        for (LeaderboardType type : LeaderboardType.values())
            this.add(type.name(), type.getLeaderboard());

        this.reloadRankings();
    }

    public void reload() {
        this.reloadRankings();
        INSTANCE.getLeaderboardHologramConfigManager().reload(false);
        INSTANCE.getLeaderboardHologramManager().reload(false);
    }

    private void reloadRankings() {
        final LeaderboardLoadContext context = new LeaderboardLoadContext(
                INSTANCE.getPlanetDataManager().getPlanetLeaderboardSync()
        );
        this.getValues().forEach(leaderboard -> leaderboard.reload(context));
    }

    public @Nullable AbstractLeaderboard getLeaderboard(@NotNull String leaderboardType) {
        return this.get(leaderboardType);
    }
}
