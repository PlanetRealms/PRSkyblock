package com.planetrealms.skyblock.player;

import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.planetrealms.commons.map.ExpiringMap;
import com.planetrealms.commons.mongo.MongoDataMapManager;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.morphia.query.FindOptions;
import com.planetrealms.morphia.query.MorphiaCursor;
import com.planetrealms.protocol.communication.player.PlayerBroadcastNotification;
import com.planetrealms.protocol.communication.player.PlayerPlanetIdChangedNotification;
import com.planetrealms.protocol.communication.player.PlayerPlaySoundNotification;
import com.planetrealms.protocol.communication.player.PlayerSendMessageNotification;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.communication.PlayerVariableModifyRequest;
import com.planetrealms.skyblock.player.variable.PlayerVariablesConfig;
import com.planetrealms.toolkit.task.Tasks;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for PRPlayer entities using Morphia.
 */
@NotNullByDefault
public class PRPlayerManager extends MongoDataMapManager<UUID, PRPlayer> {
    private final BackendRequestExecutor requestExecutor;
    @Getter
    private final BiMap<UUID, String> allDatabasePlayers = HashBiMap.create();
    private final Map<String, BiMap<UUID, RemotePlayerData>> onlinePlayers = new HashMap<>();
    @Getter
    private final Map<UUID, UUID> playerToPlanetId = new HashMap<>();
    @Getter
    private final ExpiringMap<UUID, CompletableFuture<Player>> waitingForPlayer = new ExpiringMap<>(10000); // Used when the player isn't yet available, forwarding for example

    public PRPlayerManager(
            PRSkyblock plugin,
            Datastore datastore
    ) {
        super(
                CacheBuilder.newBuilder().build(),
                datastore,
                PRPlayer.class,
                uuid -> uuid // UUID is already the Morphia @Id
        );
        this.requestExecutor = plugin.getBackendRequestExecutor();
    }

    @Override
    protected UUID extractKeyFromValue(PRPlayer value) {
        return value.getPlayerId();
    }

    @Override
    public void scheduleSaving(Runnable saveAction) {
        INSTANCE.getTaskScheduler().schedule(
                Tasks.timerAsync(INSTANCE, 600, 600, _ ->
                        this.getValues().forEach(this::saveValue)
                )
        );
    }

    @Override
    public boolean add(UUID key, PRPlayer value) {
        if (value.getPlayerName() != null)
            allDatabasePlayers.forcePut(key, value.getPlayerName());
        return super.add(key, value);
    }

    @Override
    public boolean remove(UUID key) {
        // Remove from BiMap first to keep it in sync
        allDatabasePlayers.remove(key);
        playerToPlanetId.remove(key);
        return super.remove(key);
    }

    /**
     * Sets or removes a variable on the server owning the player.
     * Offline players are loaded and saved off the main thread.
     *
     * @param value the new value, or null to remove it
     */
    public CompletableFuture<Boolean> modifyPlayerVariable(
            UUID playerId, String key, @Nullable String value
    ) {
        if (!PlayerVariablesConfig.isDefined(key))
            return CompletableFuture.completedFuture(false);

        final String server = this.getServerByPlayerId(playerId);

        if (server != null && !server.equals(INSTANCE.getServerId())) {
            return requestExecutor.forward(server, new PlayerVariableModifyRequest(playerId, key, value))
                    .exceptionally(ex -> {
                        DEBUG_LOGGER.error(
                            DebugSourceImpl.PLAYER_DATA,
                            "Failed to modify variable '" + key + "' for player " + playerId + " on " + server,
                            ex
                        );
                        return false;
                    });
        }

        // An online player's data is owned by the local cache. It is saved by the
        // existing player save/quit lifecycle; never load a second DB instance.
        if (server != null) {
            final PRPlayer player = this.getFromCache(playerId);
            if (player == null) 
                return CompletableFuture.completedFuture(false);

            if (value == null) 
                player.removePlayerVariable(key);
            else 
                player.setPlayerVariable(key, value);
            return CompletableFuture.completedFuture(true);
        }

        return CompletableFuture.supplyAsync(() -> {
            // Do not overwrite data if the player connected while this command was queued.
            if (this.getServerByPlayerId(playerId) != null) 
                return false;
            final PRPlayer player = this.get(playerId, false);
            if (player == null || this.getServerByPlayerId(playerId) != null) 
                return false;

            if (value == null) 
                player.removePlayerVariable(key);
            else 
                player.setPlayerVariable(key, value);
            this.saveValue(player);
            return true;
        }).exceptionally(ex -> {
            DEBUG_LOGGER.error(
                DebugSourceImpl.PLAYER_DATA,
                "Failed to modify variable '" + key + "' for offline player " + playerId,
                ex
            );
            return false;
        });
    }

    public @Nullable PRPlayer get(Player player) {
        return this.getFromCache(player.getUniqueId());
    }

    /**
     * Retrieves the player name by UUID from the BiMap.
     *
     * @param playerId The UUID of the player.
     * @return The player's name if found, or null if not found.
     * @implNote It is preferred to use {@link #getPlayerNameByIdSafe(UUID)} when the player name is needed for display or other purposes,
     * as it provides a safe fallback of "N/A" when the player name is not found.
     * This method should be used when you want to explicitly check for the presence of a player name and handle the null case separately.
     */
    public @Nullable String getPlayerNameById(UUID playerId) {
        // Check if the ID exists in the BiMap
        return this.allDatabasePlayers.get(playerId);
    }

    /**
     * Retrieves the player name by UUID from the BiMap.
     * If not found, returns "N/A".
     *
     * @param playerId The UUID of the player.
     * @return The player's name if found, or "N/A" if not found.
     */
    public String getPlayerNameByIdSafe(@Nullable UUID playerId) {
        if (playerId == null)
            return "N/A";
        final String name = this.getPlayerNameById(playerId);
        if (name == null)
            return "N/A";
        return name;
    }

    /**
     * Retrieves the player ID by name from the BiMap.
     *
     * @param playerName The name of the player.
     * @return The player's UUID if found, or null if not found.
     */
    public @Nullable UUID getPlayerIdByName(String playerName) {
        // Check if the name exists in the BiMap
        return this.allDatabasePlayers.inverse().get(playerName);
    }

    /**
     * Retrieves a player by their name.
     * This method first checks the cache, then the database.
     *
     * @param playerName The name of the player.
     * @return The PRPlayer object if found, or null if not found.
     */
    public @Nullable PRPlayer getPlayerByName(String playerName) {
        // Get the UUID from the BiMap
        final UUID playerId = this.allDatabasePlayers.inverse().get(playerName);
        if (playerId == null) return null; // Player not found

        // Retrieve the player from the cache or database
        return this.get(playerId);
    }

    /**
     * Updates the name associated with the specified player.
     * <p>
     * If the new name is already associated with another player, the conflicting
     * player's name is cleared and the change is persisted asynchronously. If the
     * conflicting player cannot be loaded, its stale entry is removed from the
     * cached database player mappings.
     * </p>
     * <p>
     * If the player's current name already matches {@code newName}, no changes
     * are made.
     * </p>
     *
     * @param player  the player whose name should be updated
     * @param newName the new name to associate with the player
     */
    public void setPlayerName(PRPlayer player, String newName) {
        final @Nullable String oldName = player.getPlayerName();

        if (Objects.equals(oldName, newName)) return;

        final UUID conflictingId = this.allDatabasePlayers.inverse().get(newName);

        if (conflictingId != null && !conflictingId.equals(player.getPlayerId())) {
            final PRPlayer conflictingPlayer = this.get(conflictingId);

            if (conflictingPlayer != null) {
                conflictingPlayer.setPlayerName(null);

                this.updateCachedDatabasePlayerName(
                        conflictingPlayer.getPlayerId(),
                        null,
                        newName
                );
                INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ ->
                        this.saveValue(conflictingPlayer)
                ));
            } else {
                // At minimum remove stale mapping from the BiMap
                this.allDatabasePlayers.remove(conflictingId);
            }
        }

        player.setPlayerName(newName);

        this.updateCachedDatabasePlayerName(
                player.getPlayerId(),
                newName,
                oldName
        );
    }

    /**
     * Sets the planet ID for a player in the playerToPlanetId map.
     *
     * @param playerId The UUID of the player.
     * @param planetId The UUID of the planet to associate with the player.
     */
    public void setPlayerPlanetId(UUID playerId, UUID planetId) {
        this.setPlayerPlanetId(playerId, planetId, null);
    }

    /**
     * Sets the planet ID for a player in the playerToPlanetId map and clears stale invites
     * and planet-member deferred messages for the previous planet if the association changed.
     *
     * @param playerId         The UUID of the player.
     * @param planetId         The UUID of the planet to associate with the player.
     * @param previousPlanetId Optional authoritative previous planet ID (falls back to cached mapping).
     */
    public void setPlayerPlanetId(UUID playerId, UUID planetId, @Nullable UUID previousPlanetId) {
        final UUID cachedPreviousPlanetId = this.getPlanetIdForPlayer(playerId);
        final UUID effectivePreviousPlanetId = previousPlanetId != null ? previousPlanetId : cachedPreviousPlanetId;
        final boolean changed = !effectivePreviousPlanetId.equals(planetId) || !cachedPreviousPlanetId.equals(planetId);

        if (changed) {
            INSTANCE.getCommunicator().notifyProxy(new PlayerPlanetIdChangedNotification(playerId, planetId));
            // Remove all invites involving the player, as their planet association has changed
            // FIXME is called sync! Maybe make this method async?
            INSTANCE.getPlanetInvitesManager().removeInvitesInvolvingSync(playerId);

            final var deferredMessagesManager = INSTANCE.getPlayerDeferredMessagesManager();
            if (!effectivePreviousPlanetId.equals(planetId))
                deferredMessagesManager.clearPlanetMemberDeferredMessagesAsync(playerId, effectivePreviousPlanetId);
            if (!cachedPreviousPlanetId.equals(planetId) && !cachedPreviousPlanetId.equals(effectivePreviousPlanetId))
                deferredMessagesManager.clearPlanetMemberDeferredMessagesAsync(playerId, cachedPreviousPlanetId);
        }

        playerToPlanetId.put(playerId, planetId);
    }

    /**
     * Updates the local cached player-to-planet mapping based on a remote update without
     * re-emitting proxy notifications or duplicate database cleanup.
     */
    public void updateCachedPlayerPlanetId(UUID playerId, UUID planetId) {
        playerToPlanetId.put(playerId, planetId);
    }

    /**
     * Synchronizes the cached player-to-planet mapping with a freshly loaded {@link PRPlayer}.
     * If the player's planet changed while they were offline, stale planet-member deferred messages
     * for the previously cached planet are cleared asynchronously.
     */
    public void syncPlayerPlanetId(PRPlayer player) {
        final UUID playerId = player.getPlayerId();
        final UUID actualPlanetId = player.getPlanetId();
        final UUID cachedPlanetId = this.getPlanetIdForPlayer(playerId);

        playerToPlanetId.put(playerId, actualPlanetId);

        if (!cachedPlanetId.equals(actualPlanetId)) {
            INSTANCE.getCommunicator().notifyProxy(new PlayerPlanetIdChangedNotification(playerId, actualPlanetId));
            INSTANCE.getPlayerDeferredMessagesManager().clearPlanetMemberDeferredMessagesAsync(playerId, cachedPlanetId);
        }
    }

    /**
     * Purges all data related to a player, including their planet invites and deferred messages.
     *
     * @param prPlayer The PRPlayer object to purge.
     * @implNote This method should not be called on the main thread, as it may cause server lag. It is recommended to call this method asynchronously.
     */
    public boolean purgePlayerSync(PRPlayer prPlayer) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                DebugSourceImpl.PLAYER_DATA,
                "purgePlayerSync() method should not be called on the main thread! This can cause server lag. Player ID: " + prPlayer.getPlayerId()
            );

        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
        final UUID targetId = prPlayer.getPlayerId();

        this.remove(targetId);
        planetInvitesManager.removeInvitesInvolvingSync(targetId);
        INSTANCE.getPlayerDeferredMessagesManager().removeDeferredMessages(targetId, null, null);

        final boolean playerDeleted = this.saveAction();
        final boolean invitesDeleted = planetInvitesManager.saveAction();
        return playerDeleted && invitesDeleted;
    }

    /**
     * Updates the cached database player name in the BiMap.
     * This method is used to ensure that the BiMap remains consistent with the player's name changes.
     *
     * @param uuid    The UUID of the player.
     * @param newName The new name to set for the player.
     * @param oldName The old name of the player, can be null if not known.
     */
    public void updateCachedDatabasePlayerName(UUID uuid, @Nullable String newName, @Nullable String oldName) {
        // Update BiMap
        if (oldName != null)
            this.allDatabasePlayers.inverse().remove(oldName);

        if (newName != null)
            this.allDatabasePlayers.forcePut(uuid, newName);
        else
            this.allDatabasePlayers.remove(uuid);
    }

    /**
     * Adds an online player to the online players map.
     * This method is used to track players currently online on different servers.
     *
     * @param serverName The name of the server where the player is online.
     * @param data       Remote player data.
     */
    public void addOnlinePlayer(String serverName, RemotePlayerData data) {
        // Ensure the server name exists in the map
        this.onlinePlayers.computeIfAbsent(serverName, _ -> HashBiMap.create())
                .forcePut(data.getPlayerId(), data);
    }

    /**
     * Removes an online player from the online players map.
     * This method is used to track players who have logged out or changed servers.
     *
     * @param serverName The name of the server where the player was online.
     * @param playerId   The UUID of the player to remove.
     */
    public void removeOnlinePlayer(String serverName, UUID playerId) {
        final BiMap<UUID, RemotePlayerData> serverPlayers = this.onlinePlayers.get(serverName);
        if (serverPlayers == null) return;

        serverPlayers.remove(playerId);
        if (serverPlayers.isEmpty())
            this.onlinePlayers.remove(serverName);
    }

    public void removeFromNetwork(UUID playerId) {
        this.onlinePlayers.values().removeIf(map -> map.containsKey(playerId));
    }

    /**
     * Checks if a player with the given UUID is currently online on any server.
     *
     * @param playerId The UUID of the player to check.
     * @return true if the player is online, false otherwise.
     */
    public boolean isOnline(UUID playerId) {
        if (Bukkit.getPlayer(playerId) != null)
            return true; // Player is online on this server

        // Check if the player is online on any remote server
        return this.onlinePlayers.values().stream()
                .anyMatch(biMap -> biMap.containsKey(playerId));
    }

    /**
     * Retrieves the server name where the player with the given UUID is currently online.
     *
     * @param playerId The UUID of the player.
     * @return The server name if the player is online, or null if not found.
     * The current server can be returned as well
     */
    public @Nullable String getServerByPlayerId(UUID playerId) {
        if (Bukkit.getPlayer(playerId) != null)
            return INSTANCE.getServerId();

        return this.onlinePlayers.entrySet().stream()
                .filter(entry -> entry.getValue().containsKey(playerId))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }


    /**
     * Retrieves the planet ID associated with the given player ID.
     * If the player has no associated planet, their own ID is returned.
     *
     * @param playerId The UUID of the player.
     * @return The UUID of the player's planet or the player's own UUID if no planet is associated.
     */
    public UUID getPlanetIdForPlayer(UUID playerId) {
        return playerToPlanetId.getOrDefault(playerId, playerId);
    }

    /**
     * Retrieves the remote player data from the cache. If not found, it checks if the player exists in the local cache.
     *
     * @param playerId The UUID of the player.
     * @return Remote player data, if found
     * @see #getRemotePlayerData(UUID, boolean)
     */
    public @Nullable RemotePlayerData getRemotePlayerData(UUID playerId) {
        return this.getRemotePlayerData(playerId, false);
    }

    /**
     * Retrieves the remote player data from the cache. If not found, it checks if the player exists in the local cache.
     * If loadFromDB is true, it will attempt to load the player from the database if not found in cache.
     *
     * @param playerId   The UUID of the player.
     * @param loadFromDB Whether to load from the database if not found in cache
     * @return Remote player data, if found
     */
    public @Nullable RemotePlayerData getRemotePlayerData(UUID playerId, boolean loadFromDB) {
        final RemotePlayerData remotePlayerData = this.onlinePlayers.values().stream()
                .filter(map -> map.containsKey(playerId))
                .map(map -> map.get(playerId))
                .findFirst()
                .orElse(null);
        if (remotePlayerData == null && this.has(playerId))
            return RemotePlayerData.of(this.getFromCache(playerId));

        if (remotePlayerData == null && loadFromDB) {
            final PRPlayer player = this.get(playerId, false);
            if (player != null)
                return RemotePlayerData.of(player);
        }

        return remotePlayerData;
    }

    /**
     * Retrieves a map of online players across all servers.
     * <p>
     * If includeLocal is true, the local server's online players are included.
     * If false, only remote servers' online players are included.
     *
     * @param includeLocal Whether to include the local server's online players.
     * @return A map of server names to BiMaps of player UUIDs and names.
     */
    @Unmodifiable
    public Map<String, BiMap<UUID, RemotePlayerData>> getOnlinePlayers(boolean includeLocal) {
        final String serverId = INSTANCE.getServerId();

        Map<String, BiMap<UUID, RemotePlayerData>> onlinePlayers = new HashMap<>(this.onlinePlayers);
        if (!includeLocal) {
            onlinePlayers = onlinePlayers.entrySet().stream()
                    .filter(entry -> !entry.getKey().equals(serverId))
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (_, v2) -> v2,  // In case of duplicate keys (shouldn't happen here)
                            HashMap::new
                    ));
        } else {
            final BiMap<UUID, RemotePlayerData> localPlayers = HashBiMap.create();
            for (Player player : Bukkit.getOnlinePlayers()) {
                final PRPlayer prPlayer = this.getFromCache(player.getUniqueId());
                if (prPlayer == null) continue;

                localPlayers.put(player.getUniqueId(), RemotePlayerData.of(prPlayer));
            }
            onlinePlayers.put(serverId, localPlayers);
        }

        return Collections.unmodifiableMap(onlinePlayers);
    }

    /**
     * Loads basic player data, such as skin and name into the appropriate maps.
     * <p>
     * This method populates the allDatabasePlayers BiMap with player names as keys and UUIDs as values.
     * It ensures that each name is unique, throwing an IllegalArgumentException if duplicates are found.
     *
     * @throws IllegalArgumentException if duplicate player names are found
     */
    public List<PRPlayer> getPlayerNamesProjectionSync() {
        return this.getProjectionPlayersSync("playerName");
    }

    public void loadAllBasicPlayerData(List<PRPlayer> players) {
        if (players.isEmpty()) {
            DEBUG_LOGGER.warn(DebugSourceImpl.PLAYER_DATA, "No players found in the database.");
            return;
        }

        this.allDatabasePlayers.clear();

        // Step 1: resolve duplicates by keeping the last (most recent) UUID per name
        final Map<String, UUID> nameToUuid = new HashMap<>();

        for (PRPlayer prPlayer : players) {
            final UUID uuid = prPlayer.getPlayerId();
            final String name = prPlayer.getPlayerName();

            if (name == null) {
                DEBUG_LOGGER.warn(
                    DebugSourceImpl.PLAYER_DATA,
                    "Player " + uuid + " has null name; skipping."
                );
                continue;
            }

            // Overwrite previous entry → last one wins
            nameToUuid.put(name, uuid);
        }

        // Step 2: build BiMap from the resolved mapping
        final BiMap<UUID, String> uuidToNameBi = HashBiMap.create();
        for (Map.Entry<String, UUID> e : nameToUuid.entrySet()) {
            uuidToNameBi.put(e.getValue(), e.getKey());
        }

        // Step 3: store into manager fields
        this.allDatabasePlayers.putAll(uuidToNameBi);

        DEBUG_LOGGER.info(
            DebugSourceImpl.PLAYER_DATA,
            "Loaded " + uuidToNameBi.size() + " players from the database."
        );
    }

    private List<PRPlayer> getProjectionPlayersSync(String... fields) {
        if (Bukkit.isPrimaryThread())
            throw new IllegalStateException("Player projections must run off the main thread");

        try (MorphiaCursor<PRPlayer> iterator = this.getDatastore().find(
                        PRPlayer.class,
                        new FindOptions()
                                .projection()
                                .include(fields))
                .iterator()) {
            return iterator.toList();
        }
    }

    public void loadPlayerToPlanetMap() {
        // Extract player IDs and their member planets from DB
        final Map<UUID, @Nullable UUID> playerMemberPlanets = this.extractValueFromDB("memberPlanet", UUID.class);

        playerToPlanetId.clear();

        // Populate the BiMap with each player's first member planet
        playerMemberPlanets.forEach((playerId, memberPlanet) ->
                playerToPlanetId.put(
                        playerId,
                        memberPlanet != null
                                ? memberPlanet
                                : playerId
                )
        );

        DEBUG_LOGGER.info(
            DebugSourceImpl.PLAYER_DATA,
            "Loaded " + playerToPlanetId.size() + " player-to-planet mappings."
        );
    }

    public List<PRPlayer> getLeaderboardPlayersSync() {
        return this.getProjectionPlayersSync("currencies", "totalPlayTimeMillis", "playerName");
    }

    /**
     * Plays a sound to a set of players, handling both local and remote players.
     *
     * @param playersIds Set of player UUIDs to play the sound to.
     * @param sound      The PRSound to be played.
     * @return true if at least one sound was played, false otherwise.
     */
    public boolean sendSoundToProxyPlayers(Collection<UUID> playersIds, PRSound sound) {
        final List<Player> localPlayers = playersIds.stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .toList();
        for (final var player : localPlayers)
            sound.play(player);

        final Set<UUID> remotePlayerIds = playersIds.stream()
                .filter(playerId -> Bukkit.getPlayer(playerId) == null)
                .collect(Collectors.toUnmodifiableSet());
        if (!remotePlayerIds.isEmpty()) {
            final var event = new PlayerPlaySoundNotification(remotePlayerIds, sound);
            final var eventBus = INSTANCE.getCommunicator();
            eventBus.notifyProxy(event);
        }

        return !localPlayers.isEmpty() || !remotePlayerIds.isEmpty();
    }

    /**
     * Sends a message to a set of players, handling both local and remote players.
     *
     * @param playersIds Set of player UUIDs to send the message to.
     * @param message    The Component message to be sent.
     * @return true if at least one message was sent, false otherwise.
     */
    public boolean sendMessageToProxyPlayers(Collection<UUID> playersIds, Component message) {
        final List<Player> localPlayers = playersIds.stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .toList();
        for (final var player : localPlayers)
            player.sendMessage(message);

        final Set<UUID> remotePlayerIds = playersIds.stream()
                .filter(playerId -> Bukkit.getPlayer(playerId) == null)
                .collect(Collectors.toUnmodifiableSet());
        if (!remotePlayerIds.isEmpty()) {
            final var event = new PlayerSendMessageNotification(remotePlayerIds, message);
            final var eventBus = INSTANCE.getCommunicator();
            eventBus.notifyProxy(event);
        }

        return !localPlayers.isEmpty() || !remotePlayerIds.isEmpty();
    }

    /**
     * Sends a message to all players connected to the proxy.
     *
     * @param message The Component message to be sent.
     */
    public void broadcastProxyMessage(Component message) {
        INSTANCE.getCommunicator().notifyProxy(new PlayerBroadcastNotification(message));
    }

    @Override
    public @Nullable PRPlayer createNew(UUID key) {
        return new PRPlayer(key);
    }


    public void serverShutdown() {
        this.getValues().forEach(player -> {
            if (player.getSpawnedPet() != null)
                player.getSpawnedPet().removeMob();
        });
    }
}