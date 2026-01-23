package gg.mylittleplanet.skyblock.player.playtime;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

public class PlayerPlaytimeTask extends AbstractTask {
    private final MLPPlayerManager playerManager;

    public PlayerPlaytimeTask(@NotNull MLPSkyblock plugin) {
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
