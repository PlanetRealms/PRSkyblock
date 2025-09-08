package gg.mylittleplanet.skyblock.planet.crops.task;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.crops.CropManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.block.data.Ageable;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class PlanetCropsValidityTask extends AbstractTask {
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();

    public PlanetCropsValidityTask(@NotNull JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .interval(40L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        for (PlanetInstance instance : planetManager.getValues()) {
            final PlanetData planetData = instance.getPlanetData();
            final Set<LocationData> planetCrops = planetData.getCrops();
            planetCrops.removeIf(
                    locationData -> Objects.isNull(CropManager.fromBlock(instance, locationData.toBukkitLocation().getBlock()))
            );
        }
    }
}
