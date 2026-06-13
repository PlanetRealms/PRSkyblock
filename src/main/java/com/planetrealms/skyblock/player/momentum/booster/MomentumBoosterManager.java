package com.planetrealms.skyblock.player.momentum.booster;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataManager;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.momentum.MomentumData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.List;

public class MomentumBoosterManager extends SavingDataManager<MomentumBooster> {

    public MomentumBoosterManager(@NotNull PRSkyblock plugin,
                                  @NotNull DataSavingManager dataSavingManager,
                                  @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "player/momentum_boosters.json"),
                new TypeToken<List<MomentumBooster>>() {}.getType()
        );
    }

    public @Nullable MomentumBooster getMultiplier(@NotNull MomentumData momentumData) {
        MomentumBooster highestMultiplier = null;
        for (MomentumBooster booster : this.getSet()) {
            long time = momentumData.getStreakTime();
            if (time > booster.requiredDuration())
                highestMultiplier = booster;
        }

        return highestMultiplier;
    }
}
