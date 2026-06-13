package com.planetrealms.skyblock.season.info;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class SeasonInfoManager extends SavingDataMapManager<Integer, SeasonInfo> {

    public SeasonInfoManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "seasons/season_info.json"),
                SeasonInfo[].class,
                false
        );
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().toArray(SeasonInfo[]::new);
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final SeasonInfo[] infos = (SeasonInfo[]) object;
        Arrays.stream(infos).forEach(seasonInfo ->
                this.add(seasonInfo.seasonNumber(), seasonInfo)
        );
    }
}
