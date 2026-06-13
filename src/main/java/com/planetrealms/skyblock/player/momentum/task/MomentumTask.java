package com.planetrealms.skyblock.player.momentum.task;

import com.planetrealms.skyblock.player.momentum.MomentumData;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class MomentumTask extends AbstractTask {

    public MomentumTask() {
        super(INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        INSTANCE.getPlayerManager().getValues().forEach(PRPlayer -> {
            final MomentumData data = PRPlayer.getMomentumData();
            if (data.isExpired())
                data.resetMomentumData();
        });

    }
}
