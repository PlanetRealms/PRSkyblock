package gg.mylittleplanet.skyblock.player.pet.egg.task;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggInstance;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

public class PetEggHatchTask extends AbstractTask {
    public static final String TASK_ID = "pet_egg_hatch";

    private final @NotNull PlanetInstance planetInstance;

    public PetEggHatchTask(@NotNull PlanetInstance planetInstance) {
        super(MLPSkyblock.INSTANCE);
        this.planetInstance = planetInstance;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .interval(1L)
                .timeUnit(CustomTimeUnit.SECONDS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        planetInstance.getSpawnedPetEggs().stream()
                .filter(petEggInstance -> !petEggInstance.isKilled())
                .forEach(PetEggInstance::update);
    }
}
