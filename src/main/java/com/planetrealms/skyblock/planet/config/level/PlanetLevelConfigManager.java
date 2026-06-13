package com.planetrealms.skyblock.planet.config.level;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingSingleDataManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;

public class PlanetLevelConfigManager extends SavingSingleDataManager<PlanetLevelConfig> {
    public PlanetLevelConfigManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/item_levels.json"),
                PlanetLevelConfig.class
        );
    }
}
