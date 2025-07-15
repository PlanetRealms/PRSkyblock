package gg.mylittleplanet.skyblock.player;

import com.google.common.cache.CacheBuilder;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.mongodb.client.model.Projections;
import dev.morphia.Datastore;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.database.MongoDataMapManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import org.bson.Document;
import org.bson.types.Binary;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for MLPPlayer entities using Morphia.
 */
@Getter
public class MLPPlayerManager extends MongoDataMapManager<UUID, MLPPlayer> {
    private final BiMap<UUID, String> allDatabasePlayers = HashBiMap.create();

    public MLPPlayerManager(
            @NotNull MLPSkyblock plugin,
            @NotNull Datastore datastore
    ) {
        super(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(Duration.ofMinutes(5))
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
                Tasks.timerAsync(INSTANCE, 600, 600, ctx -> {
                    saveAction.run();
                    Bukkit.getOnlinePlayers().forEach(player -> this.savePlayer(this.get(player.getUniqueId())));
                })
        );
    }


    /**
     * Gets or creates an MLPPlayer for the given UUID.
     * This method properly uses loadPartial to efficiently load a player from the database
     * only when needed, instead of loading all players or relying on a potentially incomplete cache.
     *
     * @param uuid The player UUID
     * @return The existing or new MLPPlayer instance
     */
    @Override
    public @NotNull MLPPlayer get(@NotNull UUID uuid) {
        // First check if we already have this player in memory
        MLPPlayer player = super.get(uuid);

        // If not in memory, try to load it from the database
        if (player == null) {
            Map<UUID, MLPPlayer> loaded = this.loadPartial(Collections.singleton(uuid));
            player = loaded.get(uuid);

            // If still not found, create a new player
            if (player == null) {
                player = new MLPPlayer(uuid);
                this.add(uuid, player);

                final MLPPlayer finalPlayer = player;
                INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx ->
                        this.savePlayer(finalPlayer)
                ));
            } else {
                // Add to our in-memory map if loaded from database
                // will be automatically saved to db in the next save cycle
                this.add(uuid, player);
            }
        }

        return player;
    }

    @Override
    public boolean add(@NotNull UUID key, @NotNull MLPPlayer value) {
        allDatabasePlayers.put(key, value.getPlayerName());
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

    /**
     * Saves a specific player's data immediately.
     *
     * @param player The player to save
     * @return true if save was successful
     */
    public boolean savePlayer(@NotNull MLPPlayer player) {
        try {
            allDatabasePlayers.put(player.getPlayerId(), player.getPlayerName());
            this.getDatastore().save(player);
            return true;
        } catch (Exception e) {
            this.getPlugin().getLogger().severe("Failed to save player " + player.getPlayerId() + ": " + e.getMessage());
            return false;
        }
    }

    public void setPlayerName(@NotNull UUID uuid, @NotNull String newName) {
        final MLPPlayer player = this.get(uuid);

        final String oldName = player.getPlayerName();
        if (oldName != null && oldName.equals(newName)) return; // no change

        player.setPlayerName(newName);

        this.updateCachedDatabasePlayerName(uuid, newName, oldName);
    }

    public void updateCachedDatabasePlayerName(@NotNull UUID uuid, @NotNull String newName, @Nullable String oldName) {
        // Update BiMap
        if (oldName != null)
            this.allDatabasePlayers.inverse().remove(oldName);
        this.allDatabasePlayers.put(uuid, newName);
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

    /**
     * Extracts a specific field from all players in the database.
     * <p>
     * This creates a map of UUID to the requested field value.
     *
     * @param fieldName The name of the field to extract
     * @param <T>       The type of the field value
     * @return A map of player UUIDs to their field values
     */
    @Unmodifiable
    public <T> Map<UUID, @Nullable T> extractValueFromDB(@NotNull String fieldName, @NotNull Class<T> fieldType) {
        final Map<UUID, T> result = new HashMap<>();

        try {
            String collectionName = this.getDatastore().getCollection(MLPPlayer.class).getNamespace().getCollectionName();
            List<Document> documents = this.getDatastore().getDatabase()
                    .getCollection(collectionName)
                    .find()
                    .projection(Projections.include("_id", fieldName))
                    .into(new ArrayList<>());

            for (Document doc : documents) {
                UUID uuid;
                Object id = doc.get("_id");

                if (id instanceof Binary binary) {
                    // Handle UUIDs stored as Binary (standard representation in MongoDB)
                    ByteBuffer bb = ByteBuffer.wrap(binary.getData());
                    uuid = new UUID(bb.getLong(), bb.getLong());
                } else {
                    // Handle UUIDs stored as Strings (less efficient, but possible)
                    uuid = UUID.fromString(id.toString());
                }

                T value = doc.get(fieldName, fieldType);

                result.put(uuid, value);
            }
            return result;
        } catch (Exception e) {
            this.getPlugin().getLogger().severe("Failed to extract field '" + fieldName +
                    "' from database: " + e.getMessage());
            return Collections.emptyMap();
        }
    }
}