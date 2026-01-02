package gg.mylittleplanet.skyblock.planet.advertisement.bid;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME never called!
public class PlanetAdvertisementBidTask extends AbstractTask {

    public PlanetAdvertisementBidTask() {
        super(INSTANCE);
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
        INSTANCE.getPlanetAdvertisementBidManager().tick();
    }
}
