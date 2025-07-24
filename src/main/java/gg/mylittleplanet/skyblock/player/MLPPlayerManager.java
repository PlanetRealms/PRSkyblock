package gg.mylittleplanet.skyblock.player;

import com.google.common.cache.CacheBuilder;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import dev.morphia.Datastore;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.database.MongoDataMapManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for MLPPlayer entities using Morphia.
 */
public class MLPPlayerManager extends MongoDataMapManager<UUID, MLPPlayer> {
    @Getter
    private final BiMap<UUID, String> allDatabasePlayers = HashBiMap.create();
    private final Map<String, BiMap<UUID, String>> onlinePlayers = new HashMap<>();

    public MLPPlayerManager(
            @NotNull MLPSkyblock plugin,
            @NotNull Datastore datastore
    ) {
        super(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(Duration.ofMinutes(5))
                        .removalListener(listener -> {
                            // When a player is removed from the cache, save it to the database
                            if (listener.wasEvicted() && listener.getValue() instanceof MLPPlayer player) {
                                final MLPPlayer finalPlayer = player;
                                plugin.getTaskScheduler().schedule(Tasks.async(plugin, ctx -> {
                                    final MLPPlayerManager manager = plugin.getPlayerManager();
                                    manager.saveValue(finalPlayer);
                                }));
                            }
                        })
                        .build(),
                plugin,
                datastore,
                MLPPlayer.class,
                uuid -> uuid // UUID is already the Morphia @Id
        );
    }

    @Override
    protected UUID extractKeyFromValue(MLPPlayer value) {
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
    public @Nullable MLPPlayer createNew(@NotNull UUID key) {
        return new MLPPlayer(key);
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

    public @Nullable String getPlayerNameById(@NotNull UUID playerId) {
        // Check if the ID exists in the BiMap
        return this.allDatabasePlayers.get(playerId);
    }

    public @Nullable UUID getPlayerIdByName(@NotNull String playerName) {
        // Check if the name exists in the BiMap
        return this.allDatabasePlayers.inverse().get(playerName);
    }

    public @Nullable MLPPlayer getPlayerByName(@NotNull String playerName) {
        // Get the UUID from the BiMap
        final UUID playerId = this.allDatabasePlayers.inverse().get(playerName);
        if (playerId == null) return null; // Player not found

        // Retrieve the player from the cache or database
        return this.get(playerId);
    }

    public void setPlayerName(@NotNull MLPPlayer player, @NotNull String newName) {
        final String oldName = player.getPlayerName();
        if (oldName != null && oldName.equals(newName)) return; // no change

        player.setPlayerName(newName);

        this.updateCachedDatabasePlayerName(player.getPlayerId(), newName, oldName);
    }

    public void updateCachedDatabasePlayerName(@NotNull UUID uuid, @NotNull String newName, @Nullable String oldName) {
        // Update BiMap
        if (oldName != null)
            this.allDatabasePlayers.inverse().remove(oldName);
        this.allDatabasePlayers.forcePut(uuid, newName);
    }

    public void addOnlinePlayer(@NotNull String serverName, @NotNull UUID playerId, @NotNull String playerName) {
        // Ensure the server name exists in the map
        this.onlinePlayers.computeIfAbsent(serverName, k -> HashBiMap.create())
                .forcePut(playerId, playerName);
    }

    public void removeOnlinePlayer(@NotNull String serverName, @NotNull UUID playerId) {
        final BiMap<UUID, String> serverPlayers = this.onlinePlayers.get(serverName);
        if (serverPlayers == null) return;

        serverPlayers.remove(playerId);
        if (serverPlayers.isEmpty())
            this.onlinePlayers.remove(serverName);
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

    @Unmodifiable
    public @NotNull Map<@NotNull String, @NotNull BiMap<@NotNull UUID, @NotNull String>> getOnlinePlayers(boolean includeLocal) {
        final String serverId = INSTANCE.getServerId();

        Map<String, BiMap<UUID, String>> onlinePlayers = new HashMap<>(this.onlinePlayers);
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
            final BiMap<UUID, String> localPlayers = HashBiMap.create();
            for (Player player : Bukkit.getOnlinePlayers())
                localPlayers.put(player.getUniqueId(), player.getName());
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
     * @return true if loading was successful, false otherwise
     * @throws IllegalArgumentException if duplicate player names are found
     */
    public boolean loadAllPlayerNames() {
        // Step 1: Load UUID -> Name mapping from DB
        final Map<UUID, String> uuidToName = this.extractValueFromDB("playerName", String.class);

        if (uuidToName.isEmpty()) {
            this.getPlugin().getLogger().severe("No player names found in the database.");
            return false;
        }

        this.allDatabasePlayers.clear();

        // Step 2: Populate the BiMap (UUID -> Name)
        final BiMap<UUID, String> uuidToNameBi = HashBiMap.create();
        uuidToNameBi.putAll(uuidToName);

        // Step 3: Store BiMap reference
        this.allDatabasePlayers.putAll(uuidToName);

        this.getPlugin().getLogger().info("Loaded " + uuidToName.size() + " player names from the database.");
        return true;
    }
}