package com.planetrealms.skyblock.player.playtime;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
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
        // Iterate over online players instead of streaming getValues() and looking up Bukkit.getPlayer(),
        // avoiding collection allocation churn and redundant checks on cached offline players.
        for (Player player : Bukkit.getOnlinePlayers()) {
            final PRPlayer prPlayer = playerManager.getFromCache(player.getUniqueId());
            if (prPlayer == null) continue;

            prPlayer.setTotalPlayTimeMillis(prPlayer.getTotalPlayTimeMillis() + 1000L);
        }
    }
}
