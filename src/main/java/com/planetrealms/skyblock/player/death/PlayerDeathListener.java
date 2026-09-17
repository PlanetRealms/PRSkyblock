package com.planetrealms.skyblock.player.death;

import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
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
        final PRPlayer prPlayer = playerManager.getFromCache(player.getUniqueId());
        if (prPlayer == null) return;

        prPlayer.setLastDeathData(new PlayerDeath(
                LocationDataParser.fromBukkitLocation(player.getLocation()),
                System.currentTimeMillis()
        ));
        
        // we always want players to keep inventory and not drop anything
        event.setKeepInventory(true);
        event.getDrops().clear();
        
        // we want them to always lose exp but not drop it on the ground
        event.setKeepLevel(false);
        event.setShouldDropExperience(false);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPostRespawn(PlayerPostRespawnEvent event) {
        final var player = event.getPlayer();
        final var prPlayer = playerManager.getFromCache(player.getUniqueId());
        if (prPlayer == null) return;

        player.setFireTicks(0);

        switch (INSTANCE.getServerType()) {
            case LOBBY, NETHER -> teleportManager.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
            case PLANETS -> {
                final var deathData = prPlayer.getLastDeathData();
                // if he died on his own planet, teleport him to his planet spawn, otherwise teleport him to the lobby spawn
                if (deathData != null) {
                    final var deathLocation = LocationDataParser.toBukkitLocation(deathData.deathLocation());
                    final var deathWorld = deathLocation.getWorld();
                    if (deathWorld != null) {
                        final PlanetInstance planetInstance = INSTANCE.getPlanetManager().getInstanceFromWorld(deathWorld.getName());
                        final var playerPlanetId = playerManager.getPlanetIdForPlayer(player.getUniqueId());
                        if (planetInstance != null && planetInstance.getPlanetId().equals(playerPlanetId)) {
                            final var spawnLocation = planetInstance.getPlanetData().getPlanetHomeLocation();
                            if (spawnLocation != null) {
                                final var teleportLoc = LocationDataParser.toBukkitLocation(spawnLocation);
                                if (teleportLoc.getWorld() != null)
                                    player.teleportAsync(teleportLoc);
                            }
                            return;
                        }
                    }
                }

                teleportManager.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
            }
        }
    }
}
