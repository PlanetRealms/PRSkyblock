package gg.mylittleplanet.skyblock.player;

import com.google.common.cache.CacheBuilder;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.query.FindOptions;
import gg.mylittleplanet.morphia.query.MorphiaCursor;
import gg.mylittleplanet.morphia.query.Sort;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.toolkit.mongo.MongoDataMapManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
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
    private final Map<UUID, UUID> playerToPlanetId = new HashMap<>();

    public MLPPlayerManager(
            @NotNull MLPSkyblock plugin,
            @NotNull Datastore datastore
    ) {
        super(
                CacheBuilder.newBuilder().build(),
                plugin,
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

    @Override
    public boolean add(@NotNull UUID key, @NotNull MLPPlayer value) {
        allDatabasePlayers.forcePut(key, value.getPlayerName());
        return super.add(key, value);
    }

    @Override
    public boolean remove(@NotNull UUID key) {
        // Remove from BiMap first to keep it in sync
        allDatabasePlayers.remove(key);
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
     * Sets the planet ID for a player in the playerToPlanetId map.
     *
     * @param playerId The UUID of the player.
     * @param planetId The UUID of the planet to associate with the player.
     */
    public void setPlayerPlanetId(@NotNull UUID playerId, @NotNull UUID planetId) {
        playerToPlanetId.put(playerId, planetId);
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
     * Can also return the current server name if the player is online on this server.
     */
    public @Nullable String getServerByPlayerId(@NotNull UUID playerId) {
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

        if (remotePlayerData == null)
            return loadFromDB
                    ?
                    Optional.ofNullable(this.get(playerId, false))
                            .map(RemotePlayerData::of)
                            .orElse(null)
                    : null;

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
        }

        // If includeLocal is true, add the local server's online players
        if (includeLocal) {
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
     * Loads all player names from the database into a BiMap.
     * <p>
     * This method populates the allDatabasePlayers BiMap with player names as keys and UUIDs as values.
     * It ensures that each name is unique, throwing an IllegalArgumentException if duplicates are found.
     *
     * @throws IllegalArgumentException if duplicate player names are found
     */
    public void loadAllPlayerNames() {
        // Step 1: Load UUID -> Name mapping from DB
        final Map<UUID, String> uuidToName = this.extractValueFromDB("playerName", String.class);

        if (uuidToName.isEmpty()) {
            this.getPlugin().getLogger().severe("No player names found in the database.");
            return;
        }

        this.allDatabasePlayers.clear();

        // Step 2: Populate the BiMap (UUID -> Name)
        final BiMap<UUID, String> uuidToNameBi = HashBiMap.create();
        uuidToNameBi.putAll(uuidToName);

        // Step 3: Store BiMap reference
        this.allDatabasePlayers.putAll(uuidToName);

        this.getPlugin().getLogger().info("Loaded " + uuidToName.size() + " player names from the database.");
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

        this.getPlugin().getLogger().info("Loaded " + playerToPlanetId.size() + " player-to-planet mappings.");
    }

    public @NotNull List<MLPPlayer> getPlayerLeaderboard(@NotNull MLPEconomyType economyType) {
        final String name = economyType.name().toLowerCase();
        try (MorphiaCursor<MLPPlayer> iterator = this.getDatastore().find(
                MLPPlayer.class,
                new FindOptions()
                        .projection()
                        .include(name, "playerName")
                        .sort(Sort.descending(name))).iterator()) {
            return iterator.toList();
        }
    }
}