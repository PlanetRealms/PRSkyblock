package com.planetrealms.skyblock.planet.settings.config;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Map;

public class PlanetSettingsConfigManager extends SavingDataMapManager<PlanetSettingImpl, PlanetSettingsConfig> {

    public PlanetSettingsConfigManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/planet_settings.json"),
                new TypeToken<Map<PlanetSettingImpl, PlanetSettingsConfig>>() {}.getType(),
                true
        );
    }
}
