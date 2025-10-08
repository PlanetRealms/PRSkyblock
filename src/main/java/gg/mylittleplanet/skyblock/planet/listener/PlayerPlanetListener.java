package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetDiedEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetJoinEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetLeaveEvent;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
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
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();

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
        System.out.println("TELEPORT EVENT");
        if (event.getFrom().getWorld().equals(event.getTo().getWorld())) return;
        System.out.println("HANDLE EVENT");

        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);

        final World fromWorld = event.getFrom().getWorld();
        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

        // Player is leaving their planet
        if ( planetWorldManager.isPlanetWorld(planetId, fromWorld.getName())) {
            final PlanetInstance fromPlanet = planetManager.get(planetId);
            System.out.println("LEAVE EVENT");
            new PlayerPlanetLeaveEvent(fromPlanet, mlpPlayer, event.getFrom().clone()).callEvent();
        }

        final World toWorld = event.getTo().getWorld();

        // Player is joining a planet
        if (planetWorldManager.isPlanetWorld(planetId, toWorld.getName())) {
            final PlanetInstance toPlanet = planetManager.get(planetId);
            System.out.println("JOIN EVENT");
            new PlayerPlanetJoinEvent(toPlanet, mlpPlayer).callEvent();
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerMove(PlayerMoveEvent event) {
        if (!event.hasChangedPosition()) return;

        final Player player = event.getPlayer();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet != null) {
            if (event.getTo().getY() > planet.getRegionBox().getMinY()) return;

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
