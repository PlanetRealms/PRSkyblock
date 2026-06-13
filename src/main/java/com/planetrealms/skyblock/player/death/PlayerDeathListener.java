package com.planetrealms.skyblock.player.death;

import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.toolkit.utils.LocationDataParser;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerDeathListener implements Listener {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerDeath(PlayerDeathEvent event) {
        final Player player = event.getEntity();
        final PRPlayer PRPlayer = playerManager.getFromCache(player.getUniqueId());
        if (PRPlayer == null) return;

        PRPlayer.setLastDeathData(new PlayerDeath(
                LocationDataParser.fromBukkitLocation(player.getLocation()),
                System.currentTimeMillis()
        ));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onRespawn(PlayerPostRespawnEvent event) {
        final var player = event.getPlayer();
        final var PRPlayer = playerManager.getFromCache(player.getUniqueId());
        if (PRPlayer == null) return;

        player.setFireTicks(0);
        teleportManager.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
    }
}
