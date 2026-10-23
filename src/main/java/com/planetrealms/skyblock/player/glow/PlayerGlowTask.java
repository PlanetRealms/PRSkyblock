package com.planetrealms.skyblock.player.glow;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

public class PlayerGlowTask extends AbstractTask {
    private final PlayerGlowManager manager;

    public PlayerGlowTask(@NotNull PRSkyblock plugin) {
        super(plugin);
        this.manager = plugin.getPlayerGlowManager();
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
        manager.tick();
    }
}
