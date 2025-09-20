package gg.mylittleplanet.skyblock.planet.ore_generator.type;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Arrays;

public class PlanetOreGeneratorTypeManager extends SavingDataMapManager<String, PlanetOreGeneratorType> {

    public PlanetOreGeneratorTypeManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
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
