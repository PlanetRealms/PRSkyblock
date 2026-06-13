package com.planetrealms.skyblock.leaderboard.custom;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class CustomLeaderboardTypeManager extends SavingDataMapManager<String, CustomLeaderboardType> {

    public CustomLeaderboardTypeManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "leaderboards/custom.json"),
                CustomLeaderboardType[].class,
                false
        );
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().toArray(CustomLeaderboardType[]::new);
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final CustomLeaderboardType[] leaderboardTypes = (CustomLeaderboardType[]) object;
        Arrays.stream(leaderboardTypes).forEach(leaderboardType -> this.add(leaderboardType.getLeaderboardType(), leaderboardType));
    }
}
