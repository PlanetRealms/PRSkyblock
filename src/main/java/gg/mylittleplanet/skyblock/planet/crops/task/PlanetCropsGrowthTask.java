package gg.mylittleplanet.skyblock.planet.crops.task;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCropInstance;
import gg.mylittleplanet.skyblock.planet.crops.data.CropData;
import gg.mylittleplanet.skyblock.planet.crops.event.PlanetCropGrowEvent;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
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
                    DEBUG_LOGGER.debug(
                            DebugSourceImpl.PLANET_CROPS,
                            String.format(
                                    "Removing invalid crop %s at planet %s",
                                    entry.getPlanetCrop().getCropType(),
                                    planetInstance.getPlanetId()
                            )
                    );
                    toRemove.add(entry);
                    continue;
                }

                if (!entry.canGrow()) continue;

                final CropData cropData = entry.getCropData();
                final double cropGrowthMultiplier = entry.getGrowthMultiplier();
                final float chance = cropData.growthChance() / 100;
                final double finalChance = chance * (growthMultiplier + 1) * (cropGrowthMultiplier + 1);

                if (Math.random() <= finalChance && new PlanetCropGrowEvent(planetInstance, entry).callEvent()) {
                    DEBUG_LOGGER.debug(
                            DebugSourceImpl.PLANET_CROPS,
                            String.format(
                                    "Growing crop %s at planet %s (growthMultiplier=%.2f, cropGrowthMultiplier=%.2f, finalChance=%.4f)",
                                    entry.getPlanetCrop().getCropType(),
                                    planetInstance.getPlanetId(),
                                    growthMultiplier,
                                    cropGrowthMultiplier,
                                    finalChance
                            )
                    );
                    instances.add(entry);
                }
            }

            toRemove.forEach(PlanetCropInstance::remove);
        }

        if (instances.isEmpty()) return;

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_CROPS,
                String.format("Scheduling growth for %d crop instances", instances.size())
        );
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> instances.forEach(PlanetCropInstance::grow)));
    }
}
