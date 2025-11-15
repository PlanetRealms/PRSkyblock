package gg.mylittleplanet.skyblock.planet.crops.task;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCropInstance;
import gg.mylittleplanet.skyblock.planet.crops.data.CropData;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.crops.event.PlanetCropGrowEvent;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetCropsGrowthTask extends AbstractTask {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    public PlanetCropsGrowthTask() {
        super(INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(1L)
                .async(true)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final Set<PlanetCropInstance> instances = new HashSet<>();
        for (PlanetInstance planetInstance : this.planetManager.getValues()) {
            if (!planetInstance.tickCrops()) continue;

            final PlanetData planetData = planetInstance.getPlanetData();
            final float growthMultiplier = planetData.getUpgrades().getCropsGrowthMultiplier();
            final Set<PlanetCropInstance> toRemove = new HashSet<>();

            for (PlanetCropInstance entry : planetInstance.getActiveCrops()) {
                if (!entry.isValid()) {
                    toRemove.add(entry);
                    continue;
                }

                if (!entry.canGrow()) continue;

                final CropData cropData = entry.getCropData();
                final double cropGrowthMultiplier = entry.getGrowthMultiplier();
                final float chance = cropData.growthChance() / 100;
                final double finalChance = chance * (growthMultiplier + 1) * (cropGrowthMultiplier + 1);

                if (Math.random() <= finalChance && new PlanetCropGrowEvent(planetInstance, entry).callEvent())
                    instances.add(entry);
            }

            toRemove.forEach(PlanetCropInstance::remove);
        }

        if (instances.isEmpty()) return;

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> instances.forEach(PlanetCropInstance::grow)));
    }
}
