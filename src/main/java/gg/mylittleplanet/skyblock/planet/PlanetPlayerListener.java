package gg.mylittleplanet.skyblock.planet;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Handles player quit events to manage planet shutdowns.
 * This listener ensures that when a player quits, their planets are properly shut down.
 */
@MLPListener
public class PlanetPlayerListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        System.out.println("QUIT EVENT: " + player.getName() + " (" + player.getUniqueId() + ")");

        planetManager.shutdownPlanetsForPlayer(player.getUniqueId());
    }
}
