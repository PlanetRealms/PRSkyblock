package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetEnterEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetLeaveEvent;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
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
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoin(MLPPlayerJoinEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final UUID memberPlanet = mlpPlayer.getMemberPlanet();
        if (memberPlanet == null) return;
        final PlanetData data = this.planetDataManager.get(memberPlanet);

        this.playerManager.sendMessageToProxyPlayers(
                data.getMembersUUIDs(true),
                ColorUtils.color(
                        MLPMessages.PLANET_PLAYER_NETWORK_JOIN.get(),
                        Placeholder.parsed("player", mlpPlayer.getPlayerName())
                )
        );

        this.playerManager.sendSoundToProxyPlayers(
                data.getMembersUUIDs(true),
                sounds.get("planet-player-network-join")
        );
    }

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

        final UUID memberPlanet = player.getMemberPlanet();
        if (memberPlanet == null) return;
        final PlanetData data = this.planetDataManager.get(memberPlanet);

        if (event.isSwitchingServers()) return;

        this.playerManager.sendMessageToProxyPlayers(
                data.getMembersUUIDs(true),
                ColorUtils.color(
                        MLPMessages.PLANET_PLAYER_NETWORK_QUIT.get(),
                        Placeholder.parsed("player", player.getPlayerName())
                )
        );

        this.playerManager.sendSoundToProxyPlayers(
                data.getMembersUUIDs(true),
                this.sounds.get("planet-player-network-quit")
        );
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    // We cannot use WorldChangedEvent since we trigger stuff even when he just does /planet go and teleports on the same world
    private void onPlayerSwitchWorld(PlayerTeleportEvent event) {
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);

        final World fromWorld = event.getFrom().getWorld();
        final World toWorld = event.getTo().getWorld();

        // Player is leaving their planet
        if (planetWorldManager.isPlanetWorld(fromWorld.getName()) && !fromWorld.equals(toWorld)) {
            final PlanetInstance fromPlanet = planetManager.getInstanceFromWorld(fromWorld.getName());
            if (fromPlanet != null)
                new PlayerPlanetLeaveEvent(fromPlanet, mlpPlayer, LocationDataParser.fromBukkitLocation(event.getFrom())).callEvent();
        }

        // Player is joining a planet
        if (planetWorldManager.isPlanetWorld(toWorld.getName())) {
            final PlanetInstance toPlanet = planetManager.getInstanceFromWorld(toWorld.getName());
            if (toPlanet != null) {
                final var wasAlreadyHere = fromWorld.equals(toWorld);
                new PlayerPlanetEnterEvent(toPlanet, mlpPlayer, wasAlreadyHere).callEvent();
            }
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
            teleportManager.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
        }
    }
}
