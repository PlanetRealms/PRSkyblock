package gg.mylittleplanet.skyblock.player;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

@MLPListener
public class MLPPlayerListener implements Listener {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlayerLogin(AsyncPlayerPreLoginEvent event) {
        // preload the player data
        final MLPPlayer player = playerManager.get(event.getUniqueId());
        player.setPlayerName(event.getName());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerQuit(PlayerQuitEvent event) {
        // FIXME this needs to be done differently because of members.. if he is the last member of the planet then it should be unloaded
        MLPSkyblock.INSTANCE.getPlanetWorldManager().saveWorldAsync(event.getPlayer().getUniqueId(), true);
    }
}
