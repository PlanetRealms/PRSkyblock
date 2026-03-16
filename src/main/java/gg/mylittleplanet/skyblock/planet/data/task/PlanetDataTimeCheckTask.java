package gg.mylittleplanet.skyblock.planet.data.task;

import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetDataTimeCheckTask extends AbstractTask {
    private long timestamp;

    public PlanetDataTimeCheckTask() {
        super(INSTANCE);
        this.calculateTimestamp();
    }

    public void calculateTimestamp() {
        this.timestamp = TimeUtils.getNextDayStartTimestamp();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .timeUnit(CustomTimeUnit.MINUTES)
                .interval(1L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext context) {
        if (System.currentTimeMillis() >= this.timestamp) {
            for (PlanetData data : INSTANCE.getPlanetDataManager().getValues()) {
                data.setPurchasedPointsToday(0);
                data.setAmplifiedPoints(0);
            }

            this.calculateTimestamp();
        }
    }
}
