package gg.mylittleplanet.skyblock.player.leaderboard.tasks;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

public class PlayerLeaderboardRefreshTask extends AbstractTask {
    public PlayerLeaderboardRefreshTask() {
        super(MLPSkyblock.INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        long value = PlayerConfig.Leaderboard.REFRESH_TIME.getValue().longValue();
        return TaskConfiguration.builder()
                .interval(value)
                .initialDelay(value)
                .timeUnit(CustomTimeUnit.SECONDS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        MLPSkyblock.INSTANCE.getPlayerLeaderboardHologramManager().updateHolograms();
    }
}
