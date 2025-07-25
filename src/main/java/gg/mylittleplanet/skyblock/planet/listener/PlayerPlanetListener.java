package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.event.PlayerPlanetJoinEvent;
import gg.mylittleplanet.skyblock.planet.event.PlayerPlanetLeaveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.utils.UUIDUtils;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPlanetListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet != null) {
            // Player is leaving their planet
            final MLPPlayer mlpPlayer = playerManager.get(player.getUniqueId());
            new PlayerPlanetLeaveEvent(planet, mlpPlayer, player.getLocation().clone()).callEvent();
        }

        planetManager.shutdownPlanetsForPlayer(player.getUniqueId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerSwitchWorld(PlayerTeleportEvent event) {
        if (event.getFrom().getWorld().equals(event.getTo().getWorld())) return;

        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.get(player.getUniqueId());

        final World fromWorld = event.getFrom().getWorld();
        final PlanetInstance fromPlanet = planetManager.getInstanceFromWorld(fromWorld.getName());
        if (fromPlanet != null) {
            // Player is leaving their planet
            new PlayerPlanetLeaveEvent(fromPlanet, mlpPlayer, event.getFrom().clone()).callEvent();
        }

        final World toWorld = event.getTo().getWorld();
        final PlanetInstance toPlanet = planetManager.getInstanceFromWorld(toWorld.getName());
        if (toPlanet != null) {
            // Player is joining a planet
            new PlayerPlanetJoinEvent(toPlanet, mlpPlayer).callEvent();
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        final World playerWorld = player.getWorld();

        // all planet worlds are UUIDs, so we can check if the world name is a valid UUID
        if (!UUIDUtils.isValidUUID(playerWorld.getName())) return;

        final World spawnWorld = Bukkit.getWorld(WorldManagerConfig.SPAWN_WORLD_NAME.getValue());
        player.teleportAsync(spawnWorld.getSpawnLocation());
    }
}
