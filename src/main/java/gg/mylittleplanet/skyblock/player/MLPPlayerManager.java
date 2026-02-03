package gg.mylittleplanet.skyblock.player;

import com.google.common.cache.CacheBuilder;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.mongodb.client.model.ReturnDocument;
import gg.mylittleplanet.commons.map.ExpiringMap;
import gg.mylittleplanet.commons.mongo.MongoDataMapManager;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.ModifyOptions;
import gg.mylittleplanet.morphia.query.FindOptions;
import gg.mylittleplanet.morphia.query.MorphiaCursor;
import gg.mylittleplanet.morphia.query.filters.Filters;
import gg.mylittleplanet.morphia.query.updates.UpdateOperators;
import gg.mylittleplanet.protocol.event.player.UpstreamPlayerPlanetIdChangeEvent;
import gg.mylittleplanet.protocol.event.player.UpstreamPlayerPlaySoundEvent;
import gg.mylittleplanet.protocol.event.player.UpstreamPlayerSendMessageEvent;
import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.player.exception.PlayerLockedException;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for MLPPlayer entities using Morphia.
 */
public class MLPPlayerManager extends MongoDataMapManager<UUID, MLPPlayer> {
    @Getter
    private final BiMap<UUID, String> allDatabasePlayers = HashBiMap.create();
    private final Map<String, BiMap<UUID, RemotePlayerData>> onlinePlayers = new HashMap<>();
    @Getter
    private final Map<UUID, String> playerToSkin = new HashMap<>();
    @Getter
    private final Map<UUID, UUID> playerToPlanetId = new HashMap<>();
    @Getter
    private final ExpiringMap<UUID, CompletableFuture<Player>> waitingForPlayer = new ExpiringMap<>(10000); // Used when the player isn't yet available, forwarding for example

    public MLPPlayerManager(
            @NotNull MLPSkyblock plugin,
            @NotNull Datastore datastore
    ) {
        super(
                CacheBuilder.newBuilder().build(),
                datastore,
                MLPPlayer.class,
                uuid -> uuid // UUID is already the Morphia @Id
        );
    }

    @Override
    protected @NotNull UUID extractKeyFromValue(@NotNull MLPPlayer value) {
        return value.getPlayerId();
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {
        INSTANCE.getTaskScheduler().schedule(
                Tasks.timerAsync(INSTANCE, 600, 600, ctx ->
                        this.getValues().forEach(this::saveValue)
                )
        );
    }

    public void serverShutdown() {
        for (MLPPlayer player : this.getValues()) {
            player.setLockedBy(null);
            this.add(player.getPlayerId(), player);
        }
    }

    public @Nullable MLPPlayer loadFromDatabase(@NotNull UUID key, boolean initialJoin) throws PlayerLockedException {
        final String serverId = INSTANCE.getServerId();
        final Object id = this.keyToId.apply(key);

        // Check if the player exists.
        final var existsCheck = this.datastore.find(entityClass)
                .filter(Filters.eq("playerId", id))
                .first();

        if (existsCheck == null) {
            final MLPPlayer mlpPlayer = new MLPPlayer(key);
            mlpPlayer.setLockedBy(serverId); // Lock immediately!
            mlpPlayer.setInitialJoin(initialJoin);

            try {
                // Save immediately. If this fails, another server beat us to it.
                this.datastore.save(mlpPlayer);
            } catch (Exception e) {
                // If there's an exception, it likely means another
                // server created the player in the last few milliseconds.
                return loadFromDatabase(key, initialJoin);
            }

            this.add(key, mlpPlayer);
            return mlpPlayer;
        }

        MLPPlayer data = null;
        int attempts = 0;

        // Handle locked players.
        while (data == null && attempts < 30) {
            data = this.datastore.find(entityClass)
                    .filter(Filters.eq("playerId", id), Filters.eq("lockedBy", null))
                    .modify(
                            new ModifyOptions().returnDocument(ReturnDocument.AFTER),
                            UpdateOperators.set("lockedBy", serverId)
                    );

            if (data == null) {
                attempts++;
                try {
                    Thread.sleep(100);
                } catch (InterruptedException ignored) {
                }
            }
        }

        // If we're still locked, check if the server is dead
        if (data == null) {
            final String currentlyLockedBy = existsCheck.getLockedBy();

            if (currentlyLockedBy != null && !INSTANCE.getRemoteServerManager().has(currentlyLockedBy)) {
                data = forceLoad(id, currentlyLockedBy);
            }
        }

        if (data != null) {
            this.add(key, data);
            data.setInitialJoin(initialJoin);
            return data;
        }

        // If we still have no data, they are truly locked by an active server
        throw new PlayerLockedException(key);
    }

    /**
     * Forcibly takes the server lock for a player and loads it anyway.
     * This should only be called if the server is unresponsive or crashed.
     */
    private @Nullable MLPPlayer forceLoad(@NotNull Object id, @NotNull String deadServerId) {
        try {
            return this.datastore.find(entityClass)
                    .filter(
                            Filters.eq("playerId", id),
                            Filters.eq("lockedBy", deadServerId)
                    )
                    .modify(
                            new ModifyOptions().returnDocument(ReturnDocument.AFTER),
                            UpdateOperators.set("lockedBy", INSTANCE.getServerId())
                    );
        } catch (Exception e) {
            this.logger.severe("Unable to force acquire " + id + ": " + e.getMessage());
            return null;
        }
    }

    public MLPPlayer unlockPlayer(@NotNull UUID playerId) {
        final MLPPlayer mlpPlayer = this.getFromCache(playerId);
        mlpPlayer.setLockedBy(null);
        this.saveValue(mlpPlayer);
        return mlpPlayer;
    }

    @Override
    public boolean add(@NotNull UUID key, @NotNull MLPPlayer value) {
        allDatabasePlayers.forcePut(key, value.getPlayerName());
        return super.add(key, value);
    }

    @Override
    public boolean remove(@NotNull UUID key) {
        // Remove from BiMap first to keep it in sync
        allDatabasePlayers.remove(key);
        playerToPlanetId.remove(key);
        playerToSkin.remove(key);
        return super.remove(key);
    }

    public MLPPlayer get(@NotNull Player player) {
        return this.getFromCache(player.getUniqueId());
    }

    /**
     * Retrieves the player name by UUID from the BiMap.
     *
     * @param playerId The UUID of the player.
     * @return The player's name if found, or null if not found.
     */
    public @Nullable String getPlayerNameById(@NotNull UUID playerId) {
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
    public @NotNull String getPlayerNameByIdSafe(@Nullable UUID playerId) {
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
    public @Nullable UUID getPlayerIdByName(@NotNull String playerName) {
        // Check if the name exists in the BiMap
        return this.allDatabasePlayers.inverse().get(playerName);
    }

    /**
     * Retrieves a player by their name.
     * This method first checks the cache, then the database.
     *
     * @param playerName The name of the player.
     * @return The MLPPlayer object if found, or null if not found.
     */
    public @Nullable MLPPlayer getPlayerByName(@NotNull String playerName) {
        // Get the UUID from the BiMap
        final UUID playerId = this.allDatabasePlayers.inverse().get(playerName);
        if (playerId == null) return null; // Player not found

        // Retrieve the player from the cache or database
        return this.get(playerId);
    }

    /**
     * Sets the player's name and updates the cached database player name.
     * This method is used to update the player's name in both the MLPPlayer object and the BiMap.
     *
     * @param player  The MLPPlayer object to update.
     * @param newName The new name to set for the player.
     */
    public void setPlayerName(@NotNull MLPPlayer player, @NotNull String newName) {
        final String oldName = player.getPlayerName();
        if (oldName != null && oldName.equals(newName)) return; // no change

        player.setPlayerName(newName);

        this.updateCachedDatabasePlayerName(player.getPlayerId(), newName, oldName);
    }

    /**
     * Sets the player's skin and updates the cached database skin URL.
     *
     * @param player  The MLPPlayer object to update.
     * @param skinUrl The new skin to set for the player.
     */
    public void setPlayerTexture(@NotNull MLPPlayer player, @Nullable URL skinUrl) {
        final UUID playerId = player.getPlayerId();
        if (skinUrl == null) {
            this.playerToSkin.remove(playerId);
            return;
        }

        final String skin = skinUrl.toString();
        final String oldSkin = player.getSkinTexture();
        if (oldSkin != null && oldSkin.equals(skin)) return; // no change

        player.setSkinTexture(skin);

        this.playerToSkin.put(playerId, skin);
    }

    /**
     * Get the cached texture for a player UUID.
     *
     * @param uuid UUID of the player.
     * @return Cached texture, null if not found
     */
    public @Nullable URL getPlayerTexture(@NotNull UUID uuid) {
        final String urlString = this.playerToSkin.get(uuid);
        if (urlString == null) return null;

        try {
            return URI.create(urlString).toURL();
        } catch (MalformedURLException ignored) {
        } // shouldn't ever happen

        return null;
    }

    /**
     * Sets the planet ID for a player in the playerToPlanetId map.
     *
     * @param playerId The UUID of the player.
     * @param planetId The UUID of the planet to associate with the player.
     */
    public void setPlayerPlanetId(@NotNull UUID playerId, @NotNull UUID planetId) {
        System.out.println(this.getPlanetIdForPlayer(playerId) + " vs " + planetId);
        if (!this.getPlanetIdForPlayer(playerId).equals(planetId)) {
            System.out.println("Firing event change");
            INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlayerPlanetIdChangeEvent(playerId, planetId));
        }

        playerToPlanetId.put(playerId, planetId);
    }

    /**
     * Purges all data related to a player, including their planet invites.
     *
     * @param mlpPlayer The MLPPlayer object to purge.
     */
    public void purgePlayer(@NotNull MLPPlayer mlpPlayer) {
        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
        final UUID targetId = mlpPlayer.getPlayerId();

        this.remove(targetId);
        planetInvitesManager.getInvitesForSender(targetId).forEach(invite ->
                planetInvitesManager.removeValue(invite.getPlanetId(), invite)
        );
        planetInvitesManager.getInvitesForRecipient(targetId).forEach(invite ->
                planetInvitesManager.removeValue(invite.getPlanetId(), invite)
        );
        this.saveAction();
        planetInvitesManager.saveAction();
    }

    /**
     * Updates the cached database player name in the BiMap.
     * This method is used to ensure that the BiMap remains consistent with the player's name changes.
     *
     * @param uuid    The UUID of the player.
     * @param newName The new name to set for the player.
     * @param oldName The old name of the player, can be null if not known.
     */
    public void updateCachedDatabasePlayerName(@NotNull UUID uuid, @NotNull String newName, @Nullable String oldName) {
        // Update BiMap
        if (oldName != null)
            this.allDatabasePlayers.inverse().remove(oldName);
        this.allDatabasePlayers.forcePut(uuid, newName);
    }

    /**
     * Updates the skin for a player.
     *
     * @param uuid The UUID of the player.
     * @param skin Skin URL of the player.
     */
    public void updateCachedDatabasePlayerSkin(@NotNull UUID uuid, @Nullable URL skin) {
        if (skin == null) {
            this.playerToSkin.remove(uuid);
            return;
        }

        this.playerToSkin.put(uuid, skin.toString());
    }

    /**
     * Adds an online player to the online players map.
     * This method is used to track players currently online on different servers.
     *
     * @param serverName The name of the server where the player is online.
     * @param data       Remote player data.
     */
    public void addOnlinePlayer(@NotNull String serverName, @NotNull RemotePlayerData data) {
        // Ensure the server name exists in the map
        this.onlinePlayers.computeIfAbsent(serverName, k -> HashBiMap.create())
                .forcePut(data.getPlayerId(), data);
    }

    /**
     * Removes an online player from the online players map.
     * This method is used to track players who have logged out or changed servers.
     *
     * @param serverName The name of the server where the player was online.
     * @param playerId   The UUID of the player to remove.
     */
    public void removeOnlinePlayer(@NotNull String serverName, @NotNull UUID playerId) {
        final BiMap<UUID, RemotePlayerData> serverPlayers = this.onlinePlayers.get(serverName);
        if (serverPlayers == null) return;

        serverPlayers.remove(playerId);
        if (serverPlayers.isEmpty())
            this.onlinePlayers.remove(serverName);
    }

    public void removeFromNetwork(@NotNull UUID playerId) {
        this.onlinePlayers.values().removeIf(map -> map.containsKey(playerId));
    }

    /**
     * Checks if a player with the given UUID is currently online on any server.
     *
     * @param playerId The UUID of the player to check.
     * @return true if the player is online, false otherwise.
     */
    public boolean isOnline(@NotNull UUID playerId) {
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
    public @Nullable String getServerByPlayerId(@NotNull UUID playerId) {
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
    public @NotNull UUID getPlanetIdForPlayer(@NotNull UUID playerId) {
        return playerToPlanetId.getOrDefault(playerId, playerId);
    }

    /**
     * Retrieves the remote player data from the cache. If not found, it checks if the player exists in the local cache.
     *
     * @param playerId The UUID of the player.
     * @return Remote player data, if found
     * @see #getRemotePlayerData(UUID, boolean)
     */
    public @Nullable RemotePlayerData getRemotePlayerData(@NotNull UUID playerId) {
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
    public @Nullable RemotePlayerData getRemotePlayerData(@NotNull UUID playerId, boolean loadFromDB) {
        final RemotePlayerData remotePlayerData = this.onlinePlayers.values().stream()
                .filter(map -> map.containsKey(playerId))
                .map(map -> map.get(playerId))
                .findFirst()
                .orElse(null);
        if (remotePlayerData == null && this.has(playerId))
            return RemotePlayerData.of(this.getFromCache(playerId));

        if (remotePlayerData == null && loadFromDB) {
            final MLPPlayer player = this.get(playerId, false);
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
    public @NotNull Map<@NotNull String, @NotNull BiMap<@NotNull UUID, @NotNull RemotePlayerData>> getOnlinePlayers(boolean includeLocal) {
        final String serverId = INSTANCE.getServerId();

        Map<String, BiMap<UUID, RemotePlayerData>> onlinePlayers = new HashMap<>(this.onlinePlayers);
        if (!includeLocal) {
            onlinePlayers = onlinePlayers.entrySet().stream()
                    .filter(entry -> !entry.getKey().equals(serverId))
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (v1, v2) -> v2,  // In case of duplicate keys (shouldn't happen here)
                            HashMap::new
                    ));
        } else {
            final BiMap<UUID, RemotePlayerData> localPlayers = HashBiMap.create();
            for (Player player : Bukkit.getOnlinePlayers()) {
                final MLPPlayer mlpPlayer = this.getFromCache(player.getUniqueId());
                if (mlpPlayer == null) continue;

                localPlayers.put(player.getUniqueId(), RemotePlayerData.of(mlpPlayer));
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
     * It also populates the playerToSkin map.
     *
     * @throws IllegalArgumentException if duplicate player names are found
     */
    public void loadAllBasicPlayerData() {
        // Step 1: Load players using a projection
        final List<MLPPlayer> players = this.getProjectionPlayers("playerName", "skinTexture");
        if (players.isEmpty()) {
            logger.severe("No players found in the database.");
            return;
        }

        // Step 2: Create mappings
        final Map<UUID, String> uuidToName = new HashMap<>();
        final Map<UUID, String> uuidToSkin = new HashMap<>();
        for (MLPPlayer mlpPlayer : players) {
            final UUID uuid = mlpPlayer.getPlayerId();

            uuidToName.put(uuid, mlpPlayer.getPlayerName());
            uuidToSkin.put(uuid, mlpPlayer.getSkinTexture());
        }


        this.allDatabasePlayers.clear();

        // Step 3: Populate the BiMap (UUID -> Name)
        final BiMap<UUID, String> uuidToNameBi = HashBiMap.create();
        uuidToNameBi.putAll(uuidToName);

        // Step 4: Store BiMap reference
        this.allDatabasePlayers.putAll(uuidToName);

        // Step 5: Store the skins.
        this.playerToSkin.putAll(uuidToSkin);

        logger.info("Loaded " + players.size() + " players from the database.");
    }

    private List<MLPPlayer> getProjectionPlayers(String... fields) {
        try (MorphiaCursor<MLPPlayer> iterator = this.getDatastore().find(
                        MLPPlayer.class,
                        new FindOptions()
                                .projection()
                                .include(fields))
                .iterator()) {
            return iterator.toList();
        }
    }

    public void loadPlayerToPlanetMap() {
        // Extract player IDs and their member planets from DB
        final Map<UUID, UUID> playerMemberPlanets = this.extractValueFromDB("memberPlanet", UUID.class);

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

        logger.info("Loaded " + playerToPlanetId.size() + " player-to-planet mappings.");
    }

    public @NotNull List<MLPPlayer> getPlayerLeaderboard() {
        return this.getProjectionPlayers("currencies", "customLeaderboardValues", "playerName");
    }

    /**
     * Plays a sound to a set of players, handling both local and remote players.
     *
     * @param playersIds Set of player UUIDs to play the sound to.
     * @param sound      The MLPSound to be played.
     * @return true if at least one sound was played, false otherwise.
     */
    public boolean sendSoundToProxyPlayers(@NotNull Collection<@NotNull UUID> playersIds, @NotNull MLPSound sound) {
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
            final var event = new UpstreamPlayerPlaySoundEvent(remotePlayerIds, sound);
            final var eventBus = INSTANCE.getProxyEventBus();
            eventBus.postToUpstream(event);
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
    public boolean sendMessageToProxyPlayers(@NotNull Collection<@NotNull UUID> playersIds, @NotNull Component message) {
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
            final var event = new UpstreamPlayerSendMessageEvent(remotePlayerIds, message);
            final var eventBus = INSTANCE.getProxyEventBus();
            eventBus.postToUpstream(event);
        }

        return !localPlayers.isEmpty() || !remotePlayerIds.isEmpty();
    }
}