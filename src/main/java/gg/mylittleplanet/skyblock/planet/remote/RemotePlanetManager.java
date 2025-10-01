package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.generator.RemotePlanetPlayerUpgradeGeneratorCooldownReductionEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.spawner.RemotePlanetPlayerUpgradeSpawnerTimeReductionEvent;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetBankSetBalanceEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.bank.RemotePlanetPlayerBankDepositEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.bank.RemotePlanetPlayerBankWithdrawEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteAcceptEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteRemoveEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteSentEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerJoinEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerKickEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerLeaveEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerWarpEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.bank.RemotePlanetPlayerUpgradeBankLimitEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.crops.RemotePlanetPlayerUpgradeCropsGrowthSpeedEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.member.RemotePlanetPlayerUpgradeMemberLimitEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.size.RemotePlanetPlayerUpgradeSizeEvent;
import gg.mylittleplanet.toolkit.messaging_channel.PluginMessagingChannel;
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
    private final @NotNull PluginMessagingChannel messenger;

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
    // FIXME does this return the current server name as well or just null?? If so should it be changed??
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
     * @param value the UUID of the planet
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

        final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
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
     * @param teleportLocation the location data where to teleport the player to on the remote server, can be null if not needed
     */
    public void joinRemotePlanet(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId, @Nullable LocationData teleportLocation) {
        messenger.sendToServer(player, remoteServer);

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlanetPlayerJoinEvent(planetId, player.getUniqueId(), teleportLocation), remoteServer);
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player warp.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player warping.
     */
    public void warpToRemotePlanet(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        messenger.sendToServer(player, remoteServer);

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerWarpEvent(planetId, player.getUniqueId(), remoteServer));
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player leaving the planet.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player leaving.
     */
    public void leaveRemovePlanet(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerLeaveEvent(planetId, player.getUniqueId(), remoteServer));
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player accepting the invite.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player accepting the invite.
     */
    public void acceptRemotePlanetInvite(@NotNull PlanetInvite invite, @NotNull String remoteServer) {
        final UUID planetId = invite.getPlanetId();

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerInviteAcceptEvent(planetId, invite.getRecipientId(), remoteServer, invite));
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player declining the invite.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player declining the invite.
     */
    public void inviteRemotePlanetPlayer(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId, @NotNull PlanetInvite invite) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerInviteSentEvent(
                planetId,
                player.getUniqueId(),
                invite,
                remoteServer
        ));
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player removing the invite.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player removing the invite.
     */
    public void deInviteRemotePlanetPlayer(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId, @NotNull PlanetInvite invite) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerInviteRemoveEvent(
                planetId,
                player.getUniqueId(),
                invite,
                remoteServer
        ));
    }

    /**
     * Sends an event to all remote servers while specifying the remote server to which should handle the player kick.
     * Other servers will still listen to this event, but they will only notify the planet members online on that server about the player being kicked.
     */
    public void kickRemotePlanetPlayer(@NotNull UUID senderId, @NotNull String remoteServer, @NotNull UUID planetId, @NotNull UUID targetPlayerId) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerKickEvent(planetId, senderId, targetPlayerId, remoteServer));
    }

    public void setRemotePlanetBank(@NotNull String remoteServer, @NotNull UUID planetId, long amount) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlanetBankSetBalanceEvent(planetId, amount), remoteServer);
    }

    public void withdrawRemotePlanetBank(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId, long amount) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerBankWithdrawEvent(planetId, player.getUniqueId(), amount, remoteServer));
    }

    public void depositRemotePlanetBank(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId, long amount) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerBankDepositEvent(planetId, player.getUniqueId(), amount, remoteServer));
    }

    public void upgradeRemotePlanetSize(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlanetPlayerUpgradeSizeEvent(planetId, player.getUniqueId()), remoteServer);
    }

    public void upgradeRemotePlanetMemberLimit(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerUpgradeMemberLimitEvent(planetId, player.getUniqueId(), remoteServer));
    }

    public void upgradeRemotePlanetBankLimit(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerUpgradeBankLimitEvent(planetId, player.getUniqueId(), remoteServer));
    }

    public void upgradeRemotePlanetCropsGrowthSpeed(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerUpgradeCropsGrowthSpeedEvent(planetId, player.getUniqueId(), remoteServer));
    }

    public void upgradeRemotePlanetGeneratorCooldownReduction(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerUpgradeGeneratorCooldownReductionEvent(planetId, player.getUniqueId(), remoteServer));
    }

    public void upgradeRemotePlanetSpawnerTimeReduction(@NotNull Player player, @NotNull String remoteServer, @NotNull UUID planetId) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetPlayerUpgradeSpawnerTimeReductionEvent(planetId, player.getUniqueId(), remoteServer));
    }
}
