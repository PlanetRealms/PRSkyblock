package com.planetrealms.skyblock.planet.spawners.type;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class PlanetSpawnerTypeManager extends SavingDataMapManager<String, PlanetSpawnerType> {

    public PlanetSpawnerTypeManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/spawners.json"),
                PlanetSpawnerType[].class,
                false
        );
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().toArray(PlanetSpawnerType[]::new);
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final PlanetSpawnerType[] spawners = (PlanetSpawnerType[]) object;
        Arrays.stream(spawners).forEach(spawner -> this.add(spawner.entityType().name(), spawner));
    }
}
