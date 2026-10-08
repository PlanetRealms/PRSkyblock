package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.holoeasy.event.AsyncHologramInteractEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class LeaderboardHologramListener implements Listener {

    @EventHandler
    private void onHologramInteract(AsyncHologramInteractEvent event) {
        if (!(event.getLine().getHologram() instanceof LeaderboardHologram hologram))
            return;

        final Player player = event.getPlayer();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (!player.isOnline())
                return;

            if (player.isSneaking())
                hologram.previousPage(player);
            else
                hologram.nextPage(player);
        }));
    }

    @EventHandler
    private void onPlayerQuit(PlayerQuitEvent event) {
        INSTANCE.getLeaderboardHologramManager()
                .clearPageState(event.getPlayer().getUniqueId());
    }
}
