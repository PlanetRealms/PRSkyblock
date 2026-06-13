package com.planetrealms.skyblock.planet.data.task;

import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
