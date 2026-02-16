package gg.mylittleplanet.skyblock.item.db;

import com.mongodb.client.model.ReturnDocument;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.ModifyOptions;
import gg.mylittleplanet.morphia.UpdateOptions;
import gg.mylittleplanet.morphia.query.filters.Filters;
import gg.mylittleplanet.morphia.query.updates.UpdateOperators;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.UUID;

public class TrackedItemsDB {
    public final Datastore datastore;

    public TrackedItemsDB(Datastore datastore) {
        this.datastore = datastore;
    }

    /**
     * Inserts or updates a tracked item document
     */
    public void save(TrackedItem item) {
        datastore.save(item);
    }

    /**
     * Looks up a tracked item by its ObjectId. Returns null if not found.
     */
    public TrackedItem findById(ObjectId id) {
        return datastore.find(TrackedItem.class)
                .filter(Filters.eq("_id", id))
                .first();
    }

    /**
     * Returns all tracked items originally given to a specific player
     */
    public List<TrackedItem> findByOwner(UUID ownerUuid) {
        return datastore.find(TrackedItem.class)
                .filter(Filters.eq("ownerUuid", ownerUuid))
                .stream()
                .toList();
    }

    /**
     * Updates the status of a tracked item by ObjectId
     */
    public void updateStatus(ObjectId id, TrackedItemStatus status) {
        datastore.find(TrackedItem.class)
                .filter(Filters.eq("_id", id))
                .update(new UpdateOptions(), UpdateOperators.set("status", status));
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
    public long getAndIncrementNextSequence(String itemId) {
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
     * @param itemId the custom item type identifier (e.g., "pet", "hyperion")
     * @return the current sequence number for this item type, or 0 if not found
     */
    public long getNextSequence(String itemId) {
        final ItemSequenceCounter counter = datastore.find(ItemSequenceCounter.class)
                .filter(Filters.eq("_id", itemId))
                .first();
        return counter != null ? counter.getValue() : 0L;
    }

}