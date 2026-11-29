package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.remote.communication.tp.PlayerTeleportHandleRequest;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import com.planetrealms.skyblock.player.tp.data.impl.RemoteTeleportLocationData;
import com.planetrealms.skyblock.player.tp.data.impl.RemoteTeleportPlanetData;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.toolkit.messaging_channel.PluginMessagingChannel;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Holds an in-memory cache of other servers and the planets they are currently managing (have loaded).
 * This is useful when we want to check if a planet is already loaded on another server
 */
@NotNullByDefault
public class RemotePlanetManager extends DataMapManager<String, Set<RemotePlanetData>> {
    private final PluginMessagingChannel messenger;
    private final PlanetDataManager planetDataManager;
    private final BackendRequestExecutor requestExecutor;

    public RemotePlanetManager(PRSkyblock plugin) {
        this.messenger = plugin.getPluginMessagingChannel();
        this.planetDataManager = plugin.getPlanetDataManager();
        this.requestExecutor = plugin.getBackendRequestExecutor();
    }

    /**
     * Adds a planet to the set of planets associated with the given key.
     *
     * @param key   the key to associate with the planet
     * @param value the planet data to add
     * @return true if the planet was added, false if it was already present and was replaced
     */
    public boolean add(String key, RemotePlanetData value) {
        final Set<RemotePlanetData> set = this.getOrAdd(key, HashSet::new);

        // First remove any existing planet with the same ID
        final boolean removedOld = set.removeIf(existingPlanet -> existingPlanet.getPlanetId().equals(value.getPlanetId()));

        // Then add the new planet data
        set.add(value);

        return !removedOld;
    }

    /**
     * Removes a planet from the set of planets associated with the given key.
     * If the set becomes empty, the key is removed from the map.
     *
     * @param key   the key to remove the planet from
     * @param value the planet ID to remove
     * @return true if the planet was removed, false if it was not found
     */
    public boolean removeByPlanetId(String key, UUID value) {
        final Set<RemotePlanetData> planets = this.get(key);
        if (planets == null)
            return false; // No planets associated with the key

        final boolean removed = planets.removeIf(planetData -> planetData.getPlanetId().equals(value));
        if (planets.isEmpty())
            this.remove(key); // Remove the key if no planets are left
        return removed;
    }

    /**
     * Returns the server name associated with the given planet ID.
     *
     * @param value the UUID of the planet
     * @return the server name if found, or null if no server is managing the planet
     */
    public @Nullable String getServerByPlanetId(UUID value) {
        return this.getKeys().stream()
                .filter(key -> this.get(key).stream()
                        .anyMatch(planetData -> planetData.getPlanetId().equals(value)))
                .findFirst()
                .orElse(null);
    }

    /**
     * Returns the RemotePlanetData associated with the given planet ID on the specified remote server.
     *
     * @param remoteServer the name of the remote server
     * @param value        the UUID of the planet
     * @return the RemotePlanetData if found, or null if no planet with the given ID is managed by the remote server
     */
    public @Nullable RemotePlanetData getPlanetDataByPlanetId(String remoteServer, UUID value) {
        final Set<RemotePlanetData> planets = this.get(remoteServer);
        if (planets == null) return null;

        return planets.stream()
                .filter(planetData -> planetData.getPlanetId().equals(value))
                .findFirst()
                .orElse(null);
    }

    /**
     * Returns the RemotePlanetData associated with the given planet ID across all remote servers and even the local server
     *
     * @param value the UUID of the planet
     * @param loadFromDB whether to load the planet data from the database if not found in memory. 
     *                   Do note that if this is true, it will perform a blocking database call, so use on a separate thread if possible.
     * @return the RemotePlanetData if found, or null if no planet with the given ID is not managed by any server
     */
    public @Nullable RemotePlanetData getPlanetDataByPlanetId(UUID value, boolean loadFromDB) {
        final RemotePlanetData remotePlanetData = this.getValues().stream()
                .flatMap(Set::stream)
                .filter(planetData -> planetData.getPlanetId().equals(value))
                .findFirst()
                .orElse(null);

        if (remotePlanetData == null && planetDataManager.has(value))
            return RemotePlanetData.of(planetDataManager.getFromCache(value));

        if (remotePlanetData == null && loadFromDB) {
            if (Bukkit.isPrimaryThread()) 
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_DATA,
                        String.format("Attempted to load planet data for planet %s from database on the main thread. This is a blocking operation and should be done on a separate thread.", value)
                );
            final PlanetData planetData = planetDataManager.get(value, false);
            if (planetData == null) return null;
            return RemotePlanetData.of(planetData);
        }

        return remotePlanetData;
    }

    public void joinRemotePlanet(Player player, String remoteServer, UUID planetId, @Nullable LocationData teleportLocation) {
        this.joinRemotePlanet(player, remoteServer, planetId, teleportLocation, false);
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player join.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player joining.
     *
     * @param teleportLocation the location data where to teleport the player to on the remote server, can be null if not needed
     * @param firstJoin whether this is the player's first join to their newly created planet
     */
    public void joinRemotePlanet(Player player, String remoteServer, UUID planetId, @Nullable LocationData teleportLocation, boolean firstJoin) {
        final RemoteTeleportData<?> teleportData;
        if (teleportLocation != null)
            teleportData = new RemoteTeleportLocationData(teleportLocation);
        else
            teleportData = new RemoteTeleportPlanetData(planetId, false, firstJoin);

        final BackendCommunicator communicator = INSTANCE.getCommunicator();
        requestExecutor.forward(remoteServer, new PlayerTeleportHandleRequest(
                                 player.getUniqueId(),
                                teleportData
                        ))
                .thenAccept(response -> {
                    if (response == null || !response) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_TP,
                                String.format("Failed to handle remote join teleport data for player %s to planet %s on server %s (response: %s)", player.getName(), planetId, remoteServer, response)
                        );
                        return;
                    }

                    messenger.sendToServer(player, remoteServer);
                })
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLAYER_TP,
                            String.format("Error sending PlayerTeleportHandleRequest for join of player %s to planet %s on server %s", player.getName(), planetId, remoteServer),
                            ex
                    );
                    return null;
                });
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player warp.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player warping.
     */
    public void warpToRemotePlanet(PRPlayer prPlayer, String remoteServer, UUID planetId) {
        final Player player = prPlayer.getOnlinePlayer();

        final RemoteTeleportData<?> data = new RemoteTeleportPlanetData(
                planetId,
                true
        );

        final BackendCommunicator communicator = INSTANCE.getCommunicator();
        requestExecutor.forward(remoteServer, new PlayerTeleportHandleRequest(
                                prPlayer.getPlayerId(),
                                data
                        ))
                .thenAccept(response -> {
                    if (response == null || !response) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_TP,
                                String.format("Failed to handle remote warp teleport data for player %s to planet %s on server %s (response: %s)", prPlayer.getPlayerId(), planetId, remoteServer, response)
                        );
                        return;
                    }

                    messenger.sendToServer(player, remoteServer);
                })
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLAYER_TP,
                            String.format("Error sending PlayerTeleportHandleRequest for warp of player %s to planet %s on server %s", prPlayer.getPlayerId(), planetId, remoteServer),
                            ex
                    );
                    return null;
                });
    }
}
