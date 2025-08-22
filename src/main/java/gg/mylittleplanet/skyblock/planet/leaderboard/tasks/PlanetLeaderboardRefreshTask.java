package gg.mylittleplanet.skyblock.planet.leaderboard.tasks;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

public class PlanetLeaderboardRefreshTask extends AbstractTask {
    public PlanetLeaderboardRefreshTask() {
        super(MLPSkyblock.INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        final long value = PlanetGlobalConfig.Leaderboard.REFRESH_TIME.getValue().longValue();
        return TaskConfiguration.builder()
                .initialDelay(value)
                .interval(value)
                .timeUnit(CustomTimeUnit.SECONDS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        MLPSkyblock.INSTANCE.getPlanetLeaderboardHologramManager().updateHolograms();
    }
}
