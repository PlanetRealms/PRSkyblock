package com.planetrealms.skyblock.planet.generator.type;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.List;

public class PlanetOreGeneratorTypeManager extends SavingDataFilesMapManager<String, PlanetOreGeneratorType> {

    public PlanetOreGeneratorTypeManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/generators"),
                List.of("dirt.json", "stone.json"),
                false
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String s) {
        return PlanetOreGeneratorType.class;
    }
}
