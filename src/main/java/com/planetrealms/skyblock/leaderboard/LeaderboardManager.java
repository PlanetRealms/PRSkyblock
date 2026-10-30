package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.skyblock.leaderboard.custom.CustomLeaderboardType;
import com.planetrealms.skyblock.leaderboard.impl.CustomLeaderboard;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardManager extends DataMapManager<String, AbstractLeaderboard> {

    public void loadAction() {
        for (LeaderboardType type : LeaderboardType.values())
            this.add(type.name(), type.getLeaderboard());

        for (CustomLeaderboardType type : INSTANCE.getCustomLeaderboardTypeManager().getValues())
            this.add(type.getLeaderboardType(), new CustomLeaderboard(type));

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
