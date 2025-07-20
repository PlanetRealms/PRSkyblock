package gg.mylittleplanet.skyblock.planet.remote.planet;

import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.player.*;
import gg.mylittleplanet.toolkit.data.DataMapManager;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Holds an in-memory cache of other servers and the planets they are currently managing (have loaded).
 * This is useful when we want to check if a planet is already loaded on another server
 */
@RequiredArgsConstructor
public class RemotePlanetManager extends DataMapManager<String, Set<RemotePlanetData>> {
    private final @NotNull RemotePlanetMessenger messenger;

    /**
     * Adds a planet to the set of planets associated with the given key.
     *
     * @param key   the key to associate with the planet
     * @param value the planet data to add
     * @return true if the planet was added, false if it was already present
     */
    public boolean add(@NotNull String key, @NotNull RemotePlanetData value) {
        return this.getOrAdd(key, HashSet::new).add(value);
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
     * Retrieves the key associated with a planet ID.
     *
     * @param value the planet ID to search for
     * @return the key if found, null otherwise
     */
    public @Nullable String getServerByPlanetId(@NotNull UUID value) {
        return this.getKeys().stream()
                .filter(key -> this.get(key).stream()
                        .anyMatch(planetData -> planetData.getPlanetId().equals(value)))
                .findFirst()
                .orElse(null);
    }

    public @Nullable RemotePlanetData getPlanetDataByPlanetId(@NotNull UUID value) {
        return this.getValues().stream()
                .flatMap(Set::stream)
                .filter(planetData -> planetData.getPlanetId().equals(value))
                .findFirst()
                .orElse(null);
    }

    public boolean joinRemotePlanet(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        final RemotePlanetData planetData = this.getPlanetDataByPlanetId(planetId);
        if (planetData == null) return false;

        messenger.sendToServer(player, remoteServer);

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlanetPlayerJoinEvent(planetData, player.getUniqueId()), remoteServer);

        return true;
    }

    public boolean warpToRemotePlanet(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        final RemotePlanetData planetData = this.getPlanetDataByPlanetId(planetId);
        if (planetData == null || !planetData.isPublicWarp()) return false;

        messenger.sendToServer(player, remoteServer);

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerWarpEvent(planetData, player.getUniqueId(), remoteServer));

        return true;
    }

    public boolean leaveRemovePlanet(@NotNull Player player, @NotNull UUID planetId) {
        final RemotePlanetData planetData = this.getPlanetDataByPlanetId(planetId);
        if (planetData == null) return false;

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerLeaveEvent(planetData, player.getUniqueId()));
        return true;
    }

    public boolean acceptRemotePlanetInvite(@NotNull PlanetInvite invite) {
        final UUID planetId = invite.getPlanetId();
        final RemotePlanetData planetData = this.getPlanetDataByPlanetId(planetId);
        if (planetData == null) return false;

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerInviteAcceptEvent(planetData, invite.getRecipientId(), invite));

        return true;
    }

    public boolean deleteRemotePlanetWarp(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        final RemotePlanetData planetData = this.getPlanetDataByPlanetId(planetId);
        if (planetData == null) return false;
        if (planetData.isPublicWarp()) return false;

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerDeletedWarpEvent(planetData, player.getUniqueId(), remoteServer));

        return true;
    }

    public boolean inviteRemotePlanetPlayer(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId, @NotNull PlanetInvite invite) {
        final RemotePlanetData planetData = this.getPlanetDataByPlanetId(planetId);
        if (planetData == null) return false;

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerInviteSentEvent(
                planetData,
                player.getUniqueId(),
                invite,
                remoteServer
        ));

        return true;
    }

    public boolean deInviteRemotePlanetPlayer(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId, @NotNull PlanetInvite invite) {
        final RemotePlanetData planetData = this.getPlanetDataByPlanetId(planetId);
        if (planetData == null) return false;

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerInviteRemoveEvent(
                planetData,
                player.getUniqueId(),
                invite,
                remoteServer
        ));

        return true;
    }

    public boolean kickRemotePlanetPlayer(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId, @NotNull UUID targetPlayerId) {
        final RemotePlanetData planetData = this.getPlanetDataByPlanetId(planetId);
        if (planetData == null) return false;

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerKickEvent(planetData, player.getUniqueId(), targetPlayerId, remoteServer));
        return true;
    }
}
