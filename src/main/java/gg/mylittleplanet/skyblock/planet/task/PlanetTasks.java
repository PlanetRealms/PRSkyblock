package gg.mylittleplanet.skyblock.planet.task;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.task.PlanetCropsGrowthTask;
import gg.mylittleplanet.skyblock.planet.crops.task.PlanetCropsValidityTask;
import gg.mylittleplanet.skyblock.player.pet.egg.task.PetEggHatchTask;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PlanetTasks {

    public static void scheduleOnPlanetLoad(@NotNull PlanetTaskScheduler scheduler, @NotNull PlanetInstance planetInstance) {
        scheduler.schedule(new PlanetCropsValidityTask(INSTANCE, planetInstance));
        scheduler.schedule(PlanetCropsGrowthTask.TASK_ID, new PlanetCropsGrowthTask(INSTANCE, planetInstance));
        scheduler.schedule(PetEggHatchTask.TASK_ID, new PetEggHatchTask(planetInstance));
    }
}
