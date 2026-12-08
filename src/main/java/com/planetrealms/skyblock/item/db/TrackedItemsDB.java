package com.planetrealms.skyblock.item.db;

import com.mongodb.client.model.ReturnDocument;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.morphia.ModifyOptions;
import com.planetrealms.morphia.UpdateOptions;
import com.planetrealms.morphia.query.MorphiaCursor;
import com.planetrealms.morphia.query.Query;
import com.planetrealms.morphia.query.filters.Filter;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.morphia.query.updates.UpdateOperators;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Data Access Object for TrackedItem documents in MongoDB.
 * Provides methods to save, query, and update tracked items, as well as
 * manage sequence counters for item IDs.
 *
 * @implSpec All methods in this class are ran on the same thread, so make sure to run them asynchronously to avoid blocking the main server thread.
 */
@RequiredArgsConstructor
@NotNullByDefault
public class TrackedItemsDB {
    private final Datastore datastore;

    /**
     * Inserts or updates a tracked item document
     *
     * @implSpec Should be run asynchronously to avoid blocking the main server thread
     */
    public void saveSync(TrackedItem item) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "save called on main thread for itemId: " + item.getItemId() + ", owner: " + item.getOriginalOwnerId() + ". This can cause lag spikes. Consider running this asynchronously."
            );
        datastore.save(item);
    }

    /**
     * Looks up a tracked item by its ObjectId. Returns null if not found.
     *
     * @implSpec Should be run asynchronously to avoid blocking the main server thread
     */
    public @Nullable TrackedItem findById(ObjectId id) {
        return this.findSync(Filters.eq("_id", id)).first();
    }

    /**
     * Looks up multiple tracked items by their ObjectIds in a single query.
     *
     * @implSpec Should be run asynchronously to avoid blocking the main server thread
     */
    public Map<ObjectId, TrackedItem> findByIdsSync(Collection<ObjectId> ids) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "findByIds called on main thread for " + ids.size() + " ids. This can cause lag spikes. Consider running this asynchronously."
            );
        if (ids.isEmpty())
            return Map.of();

        final Map<ObjectId, TrackedItem> result = new HashMap<>(ids.size());
        try (MorphiaCursor<TrackedItem> cursor = this.findSync(Filters.in("_id", ids)).iterator()) {
            while (cursor.hasNext()) {
                final TrackedItem item = cursor.next();
                result.put(item.getId(), item);
            }
        }
        return result;
    }

    public Query<TrackedItem> findSync(Filter... filters) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "find called on main thread with filters: " + List.of(filters) + ". This can cause lag spikes. Consider running this asynchronously."
            );
        return datastore.find(TrackedItem.class)
                .filter(filters);
    }

    /**
     * Updates the status of a tracked item by ObjectId
     *
     * @param id     the ObjectId of the tracked item to update
     * @param status the new status to set for the tracked item
     * @implSpec Should be run asynchronously to avoid blocking the main server thread
     */
    public void updateStatusSync(ObjectId id, TrackedItemStatus status) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "updateStatus called on main thread for id: " + id + ", status: " + status + ". This can cause lag spikes. Consider running this asynchronously."
            );
        this.findSync(Filters.eq("_id", id))
                .update(new UpdateOptions(), UpdateOperators.set("status", status));
    }

    /**
     * Updates the status of all tracked items with a specific itemId
     *
     * @param itemId the custom item type identifier (e.g., "pet", "hyperion") to filter by
     * @param status the new status to set for all matching tracked items
     * @implSpec Should be run asynchronously to avoid blocking the main server thread
     */
    public void updateStatusSync(String itemId, TrackedItemStatus status) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "updateStatus called on main thread for itemId: " + itemId + ", status: " + status + ". This can cause lag spikes. Consider running this asynchronously."
            );
        this.findSync(Filters.eq("itemId", itemId))
                .update(new UpdateOptions(), UpdateOperators.set("status", status));
    }

    /**
     * Finds all tracked items with a specific status. For example, this can be used to find all BLACKLISTED items to remove them on next scan.
     *
     * @param status the status to filter by
     * @return a list of tracked items matching the specified status
     * @implSpec Should be run asynchronously to avoid blocking the main server thread
     */
    public List<TrackedItem> findWithStatusSync(TrackedItemStatus status) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "findWithStatus called on main thread for status: " + status + ". This can cause lag spikes. Consider running this asynchronously."
            );
        try (MorphiaCursor<TrackedItem> cursor = this.findSync(Filters.eq("status", status)).iterator()) {
            return cursor.toList();
        }
    }

    /**
     * Atomically increments the sequence counter for a specific item type.
     * <p>
     * Each itemId maintains its own independent sequence. For example:
     * - The 499th "pet" item generated will have sequence 499
     * - The 1st "hyperion" will have sequence 1
     * <p>
     * Uses MongoDB's findAndModify with $inc to guarantee uniqueness even
     * under concurrent item creation. Upserts automatically on first use.
     *
     * @param itemId the custom item type identifier (e.g., "pet", "hyperion")
     * @return the next sequence number for this item type (starts at 1)
     * @implSpec Should be run asynchronously to avoid blocking the main server thread
     */
    public long incrementAndGetSequence(String itemId) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "incrementAndGetSequence called on main thread for itemId: " + itemId
            );
        final ItemSequenceCounter counter = datastore.find(ItemSequenceCounter.class)
                .filter(Filters.eq("_id", itemId))  // Use itemId as the counter ID
                .modify(
                        new ModifyOptions()
                                .upsert(true)
                                .returnDocument(ReturnDocument.AFTER),
                        UpdateOperators.inc("value", 1)
                );

        if (counter == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "Failed to increment sequence for itemId: " + itemId + ". This should never happen."
            );
            return 0L;
        }
        
        return counter.getValue();
    }

    /**
     * Retrieves the current sequence number for a specific item type without incrementing. Returns 0 if no counter exists yet.
     *
     * @param itemId the custom item type identifier (e.g., "pet", "hyperion")
     * @return the current sequence number for this item type, or 0 if not found
     * @implSpec Should be run asynchronously to avoid blocking the main server thread
     */
    public long getCurrentSequence(String itemId) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "getCurrentSequence called on main thread for itemId: " + itemId
            );
        final ItemSequenceCounter counter = datastore.find(ItemSequenceCounter.class)
                .filter(Filters.eq("_id", itemId))
                .first();
        return counter != null ? counter.getValue() : 0L;
    }

    /**
     * Returns a distinct list of item IDs that have at least one non-DESTROYED record.
     * Used to display valid, active item types known to the database.
     *
     * @implSpec Should be run asynchronously to avoid blocking the main server thread
     */
    public List<String> getActiveItemIdsSync() {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "getActiveItemIds called on main thread. This can cause lag spikes. Consider running this asynchronously."
            );
        return datastore.find(TrackedItem.class)
                .filter(Filters.ne("status", TrackedItemStatus.DESTROYED))
                .stream()
                .map(TrackedItem::getItemId)
                .distinct()
                .sorted()
                .toList();
    }
}