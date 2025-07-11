package gg.mylittleplanet.skyblock.world;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

@MLPListener
public class TestListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        MLPPlayer player = MLPSkyblock.INSTANCE.getPlayerManager().get(event.getPlayer().getUniqueId());
        System.out.println("PLAYER = " + player.getPlayerId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerQuit(PlayerQuitEvent event) {
        MLPSkyblock.INSTANCE.getPlanetWorldManager().saveWorldAsync(event.getPlayer().getUniqueId(), true);
    }
}
