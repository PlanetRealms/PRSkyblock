package gg.mylittleplanet.skyblock.planet.spawners.type;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

// FIXME add reload support
public class PlanetSpawnerTypeManager extends SavingDataMapManager<String, PlanetSpawnerType> {

    public PlanetSpawnerTypeManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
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
