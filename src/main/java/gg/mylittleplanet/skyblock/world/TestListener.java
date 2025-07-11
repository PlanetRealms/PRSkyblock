package gg.mylittleplanet.skyblock.world;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

@MLPListener
public class TestListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerQuit(PlayerQuitEvent event) {
        MLPSkyblock.INSTANCE.getPlanetWorldManager().saveWorldForPlayer(event.getPlayer().getUniqueId(), true);
        System.out.println("SAVED WORLD FOR PLAYER: " + event.getPlayer().getName());
    }
}
