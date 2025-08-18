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
        return TaskConfiguration.builder()
                .async(true)
                .interval(PlanetGlobalConfig.Leaderboard.REFRESH_TIME.getValue().longValue())
                .timeUnit(CustomTimeUnit.MINUTES)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        MLPSkyblock.INSTANCE.getPlanetLeaderboardManager().processLeaderboard();
    }
}
