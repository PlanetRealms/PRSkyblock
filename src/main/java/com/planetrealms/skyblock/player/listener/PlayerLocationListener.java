package com.planetrealms.skyblock.player.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.utils.LocationDataParser;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerLocationListener implements Listener {
    private final ProtocolServerType serverType = INSTANCE.getServerType();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerMove(PlayerMoveEvent event) {
        final PRPlayer prPlayer = playerManager.getFromCache(event.getPlayer().getUniqueId());
        if (prPlayer == null) return;

        prPlayer.getLastSeenLocations().put(serverType, LocationDataParser.fromBukkitLocation(event.getTo()));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerChangedWorld(PlayerTeleportEvent event) {
        final Player player = event.getPlayer();
        final PRPlayer prPlayer = playerManager.getFromCache(player.getUniqueId());
        if (prPlayer == null) return;

        prPlayer.getLastSeenLocations().put(serverType, LocationDataParser.fromBukkitLocation(player.getLocation()));
    }
}
