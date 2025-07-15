
package gg.mylittleplanet.skyblock.database;

import com.google.common.cache.Cache;
import dev.morphia.Datastore;
import dev.morphia.query.MorphiaCursor;
import dev.morphia.query.filters.Filters;
import gg.mylittleplanet.toolkit.data.DataMapManager;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.logging.Level;

/**
 * A Morphia-backed implementation of DataMapManager that provides efficient storage and retrieval
 * of key-value pairs using Morphia's entity mapping.
 *
 * <p>This implementation offers:
 * <ul>
 *     <li>Incremental updates: only changed data is persisted</li>
 *     <li>Efficient deletion using Morphia's entity management</li>
 *     <li>Bulk operation support for multiple simultaneous updates</li>
 *     <li>Partial loading for specific keys</li>
 *     <li>Change tracking to minimize database operations</li>
 * </ul>
 *
 * <p>Entities used must be annotated with Morphia's {@code @Entity}.
 *
 * @param <K> The type of map keys
 * @param <V> The entity type, must have @Id field exposed for lookup
 */
@RequiredArgsConstructor
@Getter
public abstract class MongoDataMapManager<K, V> extends DataMapManager<K, V> {
    private final @NotNull JavaPlugin plugin;
    private final @NotNull Datastore datastore;
    private final @NotNull Class<V> entityClass;
    private final @NotNull Function<K, Object> keyToId; // Used to convert map key to Morphia ID

    public MongoDataMapManager(@NotNull Cache<K, V> mapType, @NotNull JavaPlugin plugin, @NotNull Datastore datastore, @NotNull Class<V> entityClass, @NotNull Function<K, Object> keyToId) {
        super(mapType.asMap());
        this.plugin = plugin;
        this.datastore = datastore;
        this.entityClass = entityClass;
        this.keyToId = keyToId;
    }

    /**
     * Tracks keys of modified/added entries for incremental persistence.
     */
    private final Set<K> modifiedKeys = new HashSet<>();
    /**
     * Tracks keys of deleted entries for incremental persistence.
     */
    private final Set<K> deletedKeys = new HashSet<>();

    {
        this.scheduleSaving(this::saveAction);
    }

    /**
     * Adds or updates an entry and marks it for saving.
     * @param key The key being modified
     * @param value The new value
     * @return true if the entry was added/changed, false otherwise
     */
    @Override
    public boolean add(@NotNull K key, @NotNull V value) {
        modifiedKeys.add(key);
        deletedKeys.remove(key);
        return super.add(key, value);
    }

    /**
     * Removes an entry and marks it for deletion.
     * @param key The key being removed
     * @return true if removed, false otherwise
     */
    @Override
    public boolean remove(@NotNull K key) {
        deletedKeys.add(key);
        modifiedKeys.remove(key);
        return super.remove(key);
    }

    public boolean removeFromCache(@NotNull K key) {
        return super.remove(key);
    }

    /**
     * Schedules periodic saving of the map data.
     * Implementation should be provided by a concrete subclass.
     * @param saveAction The action to execute for saving
     */
    public abstract void scheduleSaving(final @NotNull Runnable saveAction);

    /**
     * Performs an incremental save: persists new/modified entities and deletes removed entities.
     * @return true if operation was successful, false otherwise
     */
    public boolean saveAction() {
        try {
            // Save or update changed entries
            for (K key : modifiedKeys) {
                V value = super.get(key);
                if (value != null) {
                    datastore.save(value);
                }
            }
            // Delete removed entries by ID
            for (K key : deletedKeys) {
                Object id = keyToId.apply(key);
                datastore.find(entityClass)
                        .filter(Filters.eq("_id", id))
                        .delete();
            }
            // Reset tracking sets after save
            modifiedKeys.clear();
            deletedKeys.clear();
            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE,
                    "Failed to save map updates with Morphia for " + entityClass.getSimpleName(), e);
            return false;
        }
    }

    /**
     * Bulk persists all values in the map. Replaces current database state.
     * @return true if load was successful, false otherwise
     */
    public boolean loadAction() {
        try (MorphiaCursor<V> loaded = datastore.find(entityClass).iterator()) {
            Map<K, V> result = new HashMap<>();

            while (loaded.hasNext()) {
                V value = loaded.next();
                // Assume V provides a public getKey() that returns K, or adapt as needed
                // This requires your V entity to provide a mapping method for the key
                K key = extractKeyFromValue(value);
                result.put(key, value);
            }
            this.set(result);
            modifiedKeys.clear();
            deletedKeys.clear();
            return true;
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE,
                    "Failed to load map from Morphia for " + entityClass.getSimpleName(), e);
            return false;
        }
    }

    /**
     * Loads entries for specific keys only.
     * @param keys The set of keys to fetch
     * @return Map of loaded entities
     */
    public Map<K, V> loadPartial(Collection<K> keys) {
        Map<K, V> result = new HashMap<>();
        try {
            for (K key : keys) {
                Object id = keyToId.apply(key);
                V value = datastore.find(entityClass)
                        .filter(Filters.eq("_id", id))
                        .first();
                if (value != null) {
                    result.put(key, value);
                }
            }
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE,
                    "Failed to load partial map from Morphia for " + entityClass.getSimpleName(), e);
        }
        return result;
    }

    /**
     * Helper for extracting a map key from an entity.
     * <p>
     * Override this method or pass in a Function if your key extraction differs.
     * </p>
     * @param value The entity value
     * @return The map key
     */
    protected abstract K extractKeyFromValue(V value);
}

