package com.planetrealms.skyblock.player.pet.egg.task;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.pet.egg.PetEggInstance;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetEggHatchingTask extends AbstractTask {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    public PetEggHatchingTask(@NotNull JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(false)
                .interval(1L)
                .timeUnit(CustomTimeUnit.SECONDS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final long now = System.currentTimeMillis();
        for (PlanetInstance planetInstance : planetManager.getValues()) {
            for (PetEggInstance petEggInstance : planetInstance.getSpawnedPetEggs()) {
                if (petEggInstance.getSpawnTimestamp() + 1000 >= now) continue;
                petEggInstance.update();
            }
        }
    }
}
