package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetEnterEvent;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetLeaveEvent;
import com.planetrealms.skyblock.planet.world.PlanetWorldManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import com.planetrealms.skyblock.player.event.PRPlayerQuitEvent;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.toolkit.utils.LocationDataParser;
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

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPlanetListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRSounds sounds = INSTANCE.getSounds();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    // FIXME when the planet server shuts down and player is put into queue, when he joins back up he is in the empty void
    @EventHandler(ignoreCancelled = true)
    public void onPlayerJoin(PRPlayerJoinEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final UUID memberPlanet = prPlayer.getMemberPlanet();
        if (memberPlanet == null) return;
        final PlanetData data = this.planetDataManager.get(memberPlanet);

        this.playerManager.sendMessageToProxyPlayers(
                data.getMembersUUIDs(true),
                ColorUtils.color(
                        PRMessages.PLANET_PLAYER_NETWORK_JOIN.get(),
                        Placeholder.parsed("player", prPlayer.getPlayerNameSafe())
                )
        );

        this.playerManager.sendSoundToProxyPlayers(
                data.getMembersUUIDs(true),
                sounds.get("planet-player-network-join")
        );
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onPlayerQuit(PRPlayerQuitEvent event) {
        final PRPlayer player = event.getPlayer();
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
                        PRMessages.PLANET_PLAYER_NETWORK_QUIT.get(),
                        Placeholder.parsed("player", player.getPlayerNameSafe())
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

        final PRPlayer prPlayer = playerManager.getFromCache(playerId);

        final World fromWorld = event.getFrom().getWorld();
        final World toWorld = event.getTo().getWorld();

        // Player is leaving their planet
        if (planetWorldManager.isPlanetWorld(fromWorld.getName()) && !fromWorld.equals(toWorld)) {
            final PlanetInstance fromPlanet = planetManager.getInstanceFromWorld(fromWorld.getName());
            if (fromPlanet != null)
                new PlayerPlanetLeaveEvent(fromPlanet, prPlayer, LocationDataParser.fromBukkitLocation(event.getFrom())).callEvent();
        }

        // Player is joining a planet
        if (planetWorldManager.isPlanetWorld(toWorld.getName())) {
            final PlanetInstance toPlanet = planetManager.getInstanceFromWorld(toWorld.getName());
            if (toPlanet != null) {
                final var wasAlreadyHere = fromWorld.equals(toWorld);
                new PlayerPlanetEnterEvent(toPlanet, prPlayer, wasAlreadyHere).callEvent();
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
            // FIXME Just let him die and make him loose XP. Rank perk can be less XP lost
            // FIXME ALSO ON DEATH IT SHOULD TP HIM TO PLANET SPAWN, NOT LOBBY
            if (event.getTo().getY() > planet.getRegionBox().getMinY()) return;

            player.setMetadata("planet-saved-location-reset", new FixedMetadataValue(INSTANCE, true));
            player.setFallDistance(0);
            teleportManager.teleportToServerSpawn(player, ProtocolServerType.LOBBY);
        }
    }
}
