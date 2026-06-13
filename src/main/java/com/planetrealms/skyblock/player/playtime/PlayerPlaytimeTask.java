package com.planetrealms.skyblock.player.playtime;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

public class PlayerPlaytimeTask extends AbstractTask {
    private final PRPlayerManager playerManager;

    public PlayerPlaytimeTask(@NotNull PRSkyblock plugin) {
        super(plugin);
        this.playerManager = plugin.getPlayerManager();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .timeUnit(CustomTimeUnit.SECONDS)
                .interval(1L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        playerManager.getValues().stream()
                .filter(player -> Bukkit.getPlayer(player.getPlayerId()) != null)
                .forEach(player ->
                        player.setTotalPlayTimeMillis(player.getTotalPlayTimeMillis() + 1000L)
                );
    }
}
