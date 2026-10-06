package com.planetrealms.skyblock.player.momentum.task;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.momentum.MomentumData;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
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
        // Optimization: Iterate only online players rather than all cached players in memory.
        // Executing 20 times/sec on the main thread, this reduces iterations from O(cached_players) to O(online_players).
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(onlinePlayer.getUniqueId());
            if (prPlayer == null) continue;

            final MomentumData data = prPlayer.getMomentumData();
            if (data.isExpired()) {
                data.resetMomentumData();
            }
        }
    }
}
