package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetPurgeEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetBankSetBalanceEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteRemoveEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteSentEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetMemberKickEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetMemberKickEvent.HandlingType;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerJoinEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerWarpEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.tp.data.RemoteTeleportData;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportLocationData;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportPlanetData;
import gg.mylittleplanet.toolkit.messaging_channel.PluginMessagingChannel;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME remove unnecessary simple event sending methods here which have only one usage or same usages in one class (Wega)

/**
 * Holds an in-memory cache of other servers and the planets they are currently managing (have loaded).
 * This is useful when we want to check if a planet is already loaded on another server
 */
public class RemotePlanetManager extends DataMapManager<String, Set<RemotePlanetData>> {
    private final @NotNull PluginMessagingChannel messenger;
    private final @NotNull PlanetDataManager planetDataManager;
    private final @NotNull MLPPlayerManager playerManager;
    private final @NotNull String serverId;

    public RemotePlanetManager(@NotNull MLPSkyblock plugin) {
        this.messenger = plugin.getPluginMessagingChannel();
        this.planetDataManager = plugin.getPlanetDataManager();
        this.playerManager = plugin.getPlayerManager();
        this.serverId = plugin.getServerId();
    }

    /**
     * Adds a planet to the set of planets associated with the given key.
     *
     * @param key   the key to associate with the planet
     * @param value the planet data to add
     * @return true if the planet was added, false if it was already present and was replaced
     */
    public boolean add(@NotNull String key, @NotNull RemotePlanetData value) {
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
    public boolean removeByPlanetId(@NotNull String key, @NotNull UUID value) {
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
    public @Nullable String getServerByPlanetId(@NotNull UUID value) {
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
    public @Nullable RemotePlanetData getPlanetDataByPlanetId(@NotNull String remoteServer, @NotNull UUID value) {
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
     * @return the RemotePlanetData if found, or null if no planet with the given ID is not managed by any server
     */
    public @Nullable RemotePlanetData getPlanetDataByPlanetId(@NotNull UUID value, boolean loadFromDB) {
        final RemotePlanetData remotePlanetData = this.getValues().stream()
                .flatMap(Set::stream)
                .filter(planetData -> planetData.getPlanetId().equals(value))
                .findFirst()
                .orElse(null);

        if (remotePlanetData == null && planetDataManager.has(value))
            return RemotePlanetData.of(planetDataManager.getFromCache(value));

        if (remotePlanetData == null && loadFromDB) {
            final PlanetData planetData = planetDataManager.get(value, false);
            if (planetData == null) return null;
            return RemotePlanetData.of(planetData);
        }

        return remotePlanetData;
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player join.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player joining.
     *
     * @param teleportLocation the location data where to teleport the player to on the remote server, can be null if not needed
     */
    public void joinRemotePlanet(@NotNull MLPPlayer mlpPlayer, @NotNull String remoteServer, @NotNull UUID planetId, @Nullable LocationData teleportLocation) {
        final Player player = mlpPlayer.getOnlinePlayer();

        final RemoteTeleportData<?> teleportData;
        if (teleportLocation != null)
            teleportData = new RemoteTeleportLocationData(teleportLocation);
        else
            teleportData = new RemoteTeleportPlanetData(planetId);

        mlpPlayer.setRemoteTeleportData(teleportData);

        messenger.sendToServer(player, remoteServer);

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlanetPlayerJoinEvent(planetId, player.getUniqueId(), teleportLocation), remoteServer);
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player warp.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player warping.
     */
    public void warpToRemotePlanet(@NotNull MLPPlayer mlpPlayer, @NotNull String remoteServer, @NotNull UUID planetId) {
        final Player player = mlpPlayer.getOnlinePlayer();

        mlpPlayer.setRemoteTeleportData(new RemoteTeleportPlanetData(
                planetId
        ));

        messenger.sendToServer(player, remoteServer);

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlanetPlayerWarpEvent(planetId, player.getUniqueId()), remoteServer);
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player kick.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player being kicked.
     */
    public void kickRemotePlanetMember(@NotNull UUID senderId, @NotNull String remoteServer, @NotNull UUID planetId, @NotNull UUID targetPlayerId) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        final EventBus<RabbitEvent> localEventBus = INSTANCE.getLocalEventBus();

        remoteEventBus.postToServer(
                new RemotePlanetMemberKickEvent(planetId, senderId, targetPlayerId, HandlingType.PLANET),
                remoteServer
        );

        final String targetPlayerServer = playerManager.getServerByPlayerId(targetPlayerId);
        if (targetPlayerServer == null || targetPlayerServer.equals(serverId))
            localEventBus.post(new RemotePlanetMemberKickEvent(planetId, senderId, targetPlayerId, HandlingType.PLAYER));
        else
            remoteEventBus.postToServer(
                    new RemotePlanetMemberKickEvent(planetId, senderId, targetPlayerId, HandlingType.PLAYER),
                    targetPlayerServer
            );
    }

    public void removeRemotePlanetInvite(@NotNull UUID planetId, @NotNull UUID playerId, @NotNull PlanetInvite invite, @NotNull String remoteServer) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        final EventBus<RabbitEvent> localEventBus = INSTANCE.getLocalEventBus();

        remoteEventBus.postToServer(
                new RemotePlanetPlayerInviteRemoveEvent(
                        planetId,
                        playerId,
                        invite,
                        RemotePlanetPlayerInviteRemoveEvent.HandlingType.REMOVE_INVITE
                ),
                remoteServer
        );

        final String targetPlayerServer = playerManager.getServerByPlayerId(invite.getRecipientId());
        if (targetPlayerServer == null || targetPlayerServer.equals(serverId))
            localEventBus.post(new RemotePlanetPlayerInviteRemoveEvent(
                    planetId,
                    playerId,
                    invite,
                    RemotePlanetPlayerInviteRemoveEvent.HandlingType.LOAD_INVITES_FOR_RECIPIENT
            ));
        else
            remoteEventBus.postToServer(
                    new RemotePlanetPlayerInviteRemoveEvent(
                            planetId,
                            playerId,
                            invite,
                            RemotePlanetPlayerInviteRemoveEvent.HandlingType.LOAD_INVITES_FOR_RECIPIENT
                    ),
                    targetPlayerServer
            );
    }

    public void sendRemotePlanetInvite(@NotNull UUID planetId, @NotNull UUID playerId, @NotNull PlanetInvite invite, @NotNull String remoteServer) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        final EventBus<RabbitEvent> localEventBus = INSTANCE.getLocalEventBus();

        remoteEventBus.postToServer(
                new RemotePlanetPlayerInviteSentEvent(
                        planetId,
                        playerId,
                        invite,
                        RemotePlanetPlayerInviteSentEvent.HandlingType.SEND_INVITE
                ),
                remoteServer
        );

        final String targetPlayerServer = playerManager.getServerByPlayerId(invite.getRecipientId());
        if (targetPlayerServer == null || targetPlayerServer.equals(serverId))
            localEventBus.post(new RemotePlanetPlayerInviteSentEvent(
                    planetId,
                    playerId,
                    invite,
                    RemotePlanetPlayerInviteSentEvent.HandlingType.LOAD_INVITES_FOR_RECIPIENT
            ));
        else
            remoteEventBus.postToServer(
                    new RemotePlanetPlayerInviteSentEvent(
                            planetId,
                            playerId,
                            invite,
                            RemotePlanetPlayerInviteSentEvent.HandlingType.LOAD_INVITES_FOR_RECIPIENT
                    ),
                    targetPlayerServer
            );
    }

    public void setRemotePlanetBank(@NotNull String remoteServer, @NotNull UUID planetId, long amount) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlanetBankSetBalanceEvent(planetId, amount), remoteServer);
    }

    public void purgeRemotePlanet(@NotNull UUID planetId, @NotNull String remoteServer) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new ForwardPlanetPurgeEvent(planetId), remoteServer);
    }
}
