package gg.mylittleplanet.skyblock.player.momentum.booster;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.momentum.MomentumData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.List;

public class MomentumBoosterManager extends SavingDataManager<MomentumBooster> {

    public MomentumBoosterManager(@NotNull MLPSkyblock plugin,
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
        if (momentumData.getStartTimestamp() == 0) return null;

        MomentumBooster highestMultiplier = null;
        for (MomentumBooster booster : this.getSet()) {
            final long time = (System.currentTimeMillis() - momentumData.getStartTimestamp()) / 1000L;
            if (time > booster.requiredDuration())
                highestMultiplier = booster;
        }

        return highestMultiplier;
    }
}
