package com.planetrealms.skyblock.planet.ore_generator.type;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class PlanetOreGeneratorTypeManager extends SavingDataMapManager<String, PlanetOreGeneratorType> {

    public PlanetOreGeneratorTypeManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "planet/ore_generators.json"),
                PlanetOreGeneratorType[].class,
                false
        );
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().toArray(PlanetOreGeneratorType[]::new);
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final PlanetOreGeneratorType[] generators = (PlanetOreGeneratorType[]) object;
        Arrays.stream(generators).forEach(generator -> this.add(generator.id(), generator));
    }
}
