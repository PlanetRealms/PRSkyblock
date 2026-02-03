package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerLocationListener implements Listener {
    private final ProtocolServerType serverType = INSTANCE.getServerType();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerMove(PlayerMoveEvent event) {
        final MLPPlayer mlpPlayer = playerManager.getFromCache(event.getPlayer().getUniqueId());
        if (mlpPlayer == null) return;

        mlpPlayer.getLastSeenLocations().put(serverType, LocationDataParser.fromBukkitLocation(event.getTo()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerChangedWorld(PlayerTeleportEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return;

        mlpPlayer.getLastSeenLocations().put(serverType, LocationDataParser.fromBukkitLocation(player.getLocation()));
    }
}
