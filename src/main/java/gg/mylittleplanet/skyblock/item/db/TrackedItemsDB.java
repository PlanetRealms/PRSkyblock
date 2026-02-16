package gg.mylittleplanet.skyblock.item.db;

import com.mongodb.client.model.ReturnDocument;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.ModifyOptions;
import gg.mylittleplanet.morphia.UpdateOptions;
import gg.mylittleplanet.morphia.query.MorphiaCursor;
import gg.mylittleplanet.morphia.query.Query;
import gg.mylittleplanet.morphia.query.filters.Filter;
import gg.mylittleplanet.morphia.query.filters.Filters;
import gg.mylittleplanet.morphia.query.updates.UpdateOperators;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Data Access Object for TrackedItem documents in MongoDB.
 * Provides methods to save, query, and update tracked items, as well as
 * manage sequence counters for item IDs.
 *
 * @implSpec All methods in this class are ran on the same thread, so make sure to run them asynchronously to avoid blocking the main server thread.
 */
public class TrackedItemsDB {
    private final @NotNull Datastore datastore;

    public TrackedItemsDB(@NotNull Datastore datastore) {
        this.datastore = datastore;
    }

    /**
     * Inserts or updates a tracked item document
     */
    public void save(@NotNull TrackedItem item) {
        datastore.save(item);
    }

    /**
     * Looks up a tracked item by its ObjectId. Returns null if not found.
     */
    public @Nullable TrackedItem findById(@NotNull ObjectId id) {
        return this.find(Filters.eq("_id", id)).first();
    }

    public @NotNull Query<TrackedItem> find(@NotNull Filter... filters) {
        return datastore.find(TrackedItem.class)
                .filter(filters);
    }

    /**
     * Updates the status of a tracked item by ObjectId
     *
     * @param id     the ObjectId of the tracked item to update
     * @param status the new status to set for the tracked item
     */
    public void updateStatus(@NotNull ObjectId id, @NotNull TrackedItemStatus status) {
        this.find(Filters.eq("_id", id))
                .update(new UpdateOptions(), UpdateOperators.set("status", status));
    }

    /**
     * Updates the status of all tracked items with a specific itemId
     *
     * @param itemId the custom item type identifier (e.g., "pet", "hyperion") to filter by
     * @param status the new status to set for all matching tracked items
     */
    public void updateStatus(@NotNull String itemId, @NotNull TrackedItemStatus status) {
        this.find(Filters.eq("itemId", itemId))
                .update(new UpdateOptions(), UpdateOperators.set("status", status));
    }

    public @NotNull List<@NotNull TrackedItem> findWithStatus(@NotNull TrackedItemStatus status) {
        try (MorphiaCursor<TrackedItem> cursor = this.find(Filters.eq("status", status)).iterator()) {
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
     */
    public long incrementAndGetSequence(@NotNull String itemId) {
        final ItemSequenceCounter counter = datastore.find(ItemSequenceCounter.class)
                .filter(Filters.eq("_id", itemId))  // Use itemId as the counter ID
                .modify(
                        new ModifyOptions()
                                .upsert(true)
                                .returnDocument(ReturnDocument.AFTER),
                        UpdateOperators.inc("value", 1)
                );

        return counter.getValue();
    }

    /**
     * Retrieves the current sequence number for a specific item type without incrementing. Returns 0 if no counter exists yet.
     *
     * @param itemId the custom item type identifier (e.g., "pet", "hyperion")
     * @return the current sequence number for this item type, or 0 if not found
     */
    public long getCurrentSequence(@NotNull String itemId) {
        final ItemSequenceCounter counter = datastore.find(ItemSequenceCounter.class)
                .filter(Filters.eq("_id", itemId))
                .first();
        return counter != null ? counter.getValue() : 0L;
    }
}