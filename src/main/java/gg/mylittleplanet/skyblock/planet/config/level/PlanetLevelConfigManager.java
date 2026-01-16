package gg.mylittleplanet.skyblock.planet.config.level;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingSingleDataManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;

public class PlanetLevelConfigManager extends SavingSingleDataManager<PlanetLevelConfig> {
    public PlanetLevelConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/item_levels.json"),
                PlanetLevelConfig.class
        );
    }
}
