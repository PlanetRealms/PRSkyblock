package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetDeathEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetPlayerDeathListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerDeath(PlayerDeathEvent event) {
        final Player player = event.getEntity();
        final var playerId = player.getUniqueId();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);
        if (mlpPlayer == null) return;

        final var worldName = player.getWorld().getName();

        if (!planetManager.isPlanetWorldOfPlayer(playerId, worldName)) return;
        final var planetInstance = planetManager.getInstanceFromWorld(worldName);
        if (planetInstance == null) return;

       // planetInstance.getPlanetData().getSavedPlayerLocations().remove(playerId);
        new PlayerPlanetDeathEvent(planetInstance, mlpPlayer).callEvent();
        System.out.println("REMOVED SAVED LOCATION FOR PLAYER " + player.getName() + " ON PLANET " + planetInstance.getPlanetData().getPlanetId());
    }
}
