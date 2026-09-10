package com.planetrealms.skyblock.planet.crops.task;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.crops.PlanetCropInstance;
import com.planetrealms.skyblock.planet.crops.data.CropData;
import com.planetrealms.skyblock.planet.crops.event.PlanetCropGrowEvent;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
