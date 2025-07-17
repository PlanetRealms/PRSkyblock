package gg.mylittleplanet.skyblock.player;

import com.google.common.cache.CacheBuilder;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import dev.morphia.Datastore;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.database.MongoDataMapManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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
}