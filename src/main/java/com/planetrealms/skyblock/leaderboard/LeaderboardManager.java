package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.commons.data.DataMapManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardManager extends DataMapManager<String, AbstractLeaderboard> {

    public void loadAction() {
        for (LeaderboardType type : LeaderboardType.values())
            this.add(type.name(), type.getLeaderboard());

        this.getValues().forEach(AbstractLeaderboard::reload);
    }

    public void reload() {
        this.getValues().forEach(AbstractLeaderboard::reload);
        INSTANCE.getLeaderboardHologramManager().reload();
    }

    public @Nullable AbstractLeaderboard getLeaderboard(@NotNull String leaderboardType) {
        return this.get(leaderboardType);
    }
}
