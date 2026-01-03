package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetJoinEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetLeaveEvent;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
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
    private void onPlayerQuit(MLPPlayerQuitEvent event) {
        final MLPPlayer player = event.getPlayer();
        final LocationData locationData = player.getLastSeenLocations().get(INSTANCE.getServerType());

        if (locationData != null) {
            final String worldName = locationData.worldName();
            final PlanetInstance planet = planetManager.getInstanceFromWorld(worldName);
            if (planet != null)
                new PlayerPlanetLeaveEvent(planet, player, locationData).callEvent();
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    // We are using the TeleportEvent instead of the ChangedWorldEvent to save the last player location properly
    private void onPlayerSwitchWorld(PlayerTeleportEvent event) {
        System.out.println("TELEPORT EVENT " + event.getPlayer().getName() + " = " + event.getFrom().getWorld().getName() + " -> " + event.getTo().getWorld().getName());
        if (event.getFrom().getWorld().equals(event.getTo().getWorld())) return;

        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);

        final World fromWorld = event.getFrom().getWorld();

        // Player is leaving their planet
        if (planetWorldManager.isPlanetWorld(fromWorld.getName())) {
            final PlanetInstance fromPlanet = planetManager.getInstanceFromWorld(fromWorld.getName());
            if (fromPlanet != null)
                new PlayerPlanetLeaveEvent(fromPlanet, mlpPlayer, LocationData.fromBukkitLocation(event.getFrom())).callEvent();
        }

        final World toWorld = event.getTo().getWorld();
        System.out.println("TO WORLD: " + toWorld.getName());
        System.out.println("TO IS PLANET WORLD: " + planetWorldManager.isPlanetWorld(toWorld.getName()));

        // Player is joining a planet
        if (planetWorldManager.isPlanetWorld(toWorld.getName())) {
            final PlanetInstance toPlanet = planetManager.getInstanceFromWorld(toWorld.getName());
            System.out.println("PLANET JOIN EVENT = " + player.getName());
            if (toPlanet != null)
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
            player.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
        }
    }
}
