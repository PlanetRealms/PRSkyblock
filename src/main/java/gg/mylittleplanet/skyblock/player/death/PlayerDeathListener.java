package gg.mylittleplanet.skyblock.player.death;

import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerType;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerDeathListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerDeath(PlayerDeathEvent event) {
        final Player player = event.getEntity();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return;

        mlpPlayer.setLastDeathData(new PlayerDeath(
                LocationDataParser.fromBukkitLocation(player.getLocation()),
                System.currentTimeMillis()
        ));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onRespawn(PlayerPostRespawnEvent event) {
        final var player = event.getPlayer();
        final var mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return;

        player.setFireTicks(0);
        teleportManager.teleportToServerSpawn(player, RemoteServerType.LOBBY);
    }
}
