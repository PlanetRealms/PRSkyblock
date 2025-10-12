package gg.mylittleplanet.skyblock.player.death;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

@MLPListener
public class PlayerDeathListener implements Listener {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerDeath(PlayerDeathEvent event) {
        final Player player = event.getEntity();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return;

        mlpPlayer.setLastDeathData(new PlayerDeath(
                LocationData.fromBukkitLocation(player.getLocation()),
                System.currentTimeMillis()
        ));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onRespawn(PlayerRespawnEvent event) {
        event.setRespawnLocation(WorldManagerConfig.SPAWN_LOCATION.get());
    }
}
