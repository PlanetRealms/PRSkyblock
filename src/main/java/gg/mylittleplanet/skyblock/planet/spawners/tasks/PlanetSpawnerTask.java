package gg.mylittleplanet.skyblock.planet.spawners.tasks;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.spawners.PlanetSpawnerInstance;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

public class PlanetSpawnerTask extends AbstractTask {
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();

    public PlanetSpawnerTask(@NotNull JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .timeUnit(CustomTimeUnit.SECONDS)
                .interval(1L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        this.planetManager.getValues().stream()
                .map(PlanetInstance::getActiveSpawners)
                .flatMap(Collection::stream)
                .forEach(PlanetSpawnerInstance::tick);
    }
}
