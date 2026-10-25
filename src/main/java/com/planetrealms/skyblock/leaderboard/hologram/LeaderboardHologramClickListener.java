package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.protocol.annotation.PRListener;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.holoeasy.event.AsyncHologramInteractEvent;
import org.holoeasy.line.InteractionLine;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class LeaderboardHologramClickListener implements Listener {

    @EventHandler
    private void onPlayerQuit(PlayerQuitEvent event) {
        for (LeaderboardHologram hologram : INSTANCE.getLeaderboardHologramManager().getOrderedHolograms())
            hologram.clearPlayer(event.getPlayer().getUniqueId());
    }

    @EventHandler
    private void onHologramClick(AsyncHologramInteractEvent event) {
        if (!(event.getLine() instanceof InteractionLine)) return;
        if (!(event.getLine().getHologram() instanceof LeaderboardHologram hologram)) return;

        // PacketEvents fires the interaction event off-thread. Refresh hologram packets on the main thread.
        final Player player = event.getPlayer();
        Bukkit.getScheduler().runTask(INSTANCE, () -> {
            if (player.isOnline())
                hologram.nextPage(player);
        });
    }
}
