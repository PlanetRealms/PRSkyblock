package com.planetrealms.skyblock.player.glow;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public class PlayerGlowTask extends AbstractTask {
    private final PlayerGlowManager manager;

    public PlayerGlowTask(PRSkyblock plugin) {
        super(plugin);
        this.manager = plugin.getPlayerGlowManager();
    }

    @Override
    protected TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(TaskContext taskContext) {
        manager.tick();
    }
}
