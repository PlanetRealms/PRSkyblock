package com.planetrealms.skyblock.planet.spawner.type;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class PlanetSpawnerTypeManager extends SavingDataFilesMapManager<String, PlanetSpawnerType> {

    public PlanetSpawnerTypeManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/spawners"),
                List.of("cow.json", "pig.json"),
                false
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String s) {
        return PlanetSpawnerType.class;
    }
}
