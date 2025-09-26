package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetDiedEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetJoinEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetLeaveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPlanetListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet != null) {
            // Player is leaving their planet
            final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
            new PlayerPlanetLeaveEvent(planet, mlpPlayer, player.getLocation().clone()).callEvent();
        }

        planetManager.shutdownPlanetsForPlayer(player.getUniqueId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerSwitchWorld(PlayerTeleportEvent event) {
        if (event.getFrom().getWorld().equals(event.getTo().getWorld())) return;

        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);

        final World fromWorld = event.getFrom().getWorld();
        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

        // Player is leaving their planet
        if (fromWorld.getName().equals(planetId.toString())) {
            final PlanetInstance fromPlanet = planetManager.get(planetId);
            new PlayerPlanetLeaveEvent(fromPlanet, mlpPlayer, event.getFrom().clone()).callEvent();
        }

        final World toWorld = event.getTo().getWorld();

        // Player is joining a planet
        if (toWorld.getName().equals(planetId.toString())) {
            final PlanetInstance toPlanet = planetManager.get(planetId);
            new PlayerPlanetJoinEvent(toPlanet, mlpPlayer).callEvent();
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(MLPPlayerJoinEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        assert player != null;

        if (mlpPlayer.getLastSeenLocation() == null) {
            this.teleportToSpawn(player);
            return;
        }

        teleportManager.teleportSafely(player, mlpPlayer.getLastSeenLocation())
                .exceptionally(ex -> {
                    ErrorLog.unexpectedError(player, "Failed to teleport player " + player.getName() + " to their last seen location", ex);
                    this.teleportToSpawn(player);
                    return null;
                });
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerMove(PlayerMoveEvent event) {
        if (!event.hasChangedPosition()) return;

        final Player player = event.getPlayer();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet != null) {
            if (event.getTo().getY() > planet.getPlanetData().getPlanetConfig().voidYLevel()) return;

            player.setMetadata("planet-saved-location-reset", new FixedMetadataValue(INSTANCE, true));
            player.setFallDistance(0);
            this.teleportToSpawn(player);

            final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
            new PlayerPlanetDiedEvent(planet, mlpPlayer).callEvent();
        }
    }

    private void teleportToSpawn(Player player) {
        final World spawnWorld = Bukkit.getWorld(WorldManagerConfig.SPAWN_WORLD_NAME.get());
        player.teleportAsync(spawnWorld.getSpawnLocation());
    }
}
