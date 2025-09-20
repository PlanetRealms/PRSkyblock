package gg.mylittleplanet.skyblock.planet.settings.config;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class PlanetSettingsConfigManager extends SavingDataMapManager<PlanetSettingImpl, PlanetSettingsConfig> {

    public PlanetSettingsConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/planet_settings.json"),
                new TypeToken<Map<PlanetSettingImpl, PlanetSettingsConfig>>() {}.getType(),
                true
        );
    }

    public @NotNull Map<PlanetSettingImpl, PlanetSettingsConfig> getSorted() {
        return this.getMap().entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.comparingInt(PlanetSettingsConfig::priority)))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }
}
