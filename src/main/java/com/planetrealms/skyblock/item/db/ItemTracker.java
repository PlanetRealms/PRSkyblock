package com.planetrealms.skyblock.item.db;

import com.planetrealms.morphia.Datastore;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.item.db.flagged.FlaggedItemDumpsDB;
import com.planetrealms.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Provides methods to stamp custom items with tracking metadata and read that metadata back.
 * It interacts with the TrackedItemsDB to persist tracking information and uses PersistentDataContainer
 * to store the tracking ID directly on the ItemStack.
 */
@RequiredArgsConstructor
// FIXME implement on all items that make sense to have it
public class ItemTracker {
    @Getter
    private final @NotNull TrackedItemsDB trackedItemsDB;
    @Getter
    private final @NotNull FlaggedItemDumpsDB flaggedItemDumpsDB;
    private final @NotNull Datastore datastore;

    public ItemTracker(@NotNull Datastore datastore) {
        this.datastore = datastore;
        this.trackedItemsDB = new TrackedItemsDB(datastore);
        this.flaggedItemDumpsDB = new FlaggedItemDumpsDB(datastore);
    }

    /**
     * Stamps a custom item with tracking metadata and persists it to the database.
     * <p>
     * Call this immediately after building your custom ItemStack. Every code path
     * that creates a tracked item must go through here - if even one path skips it,
     * you'll have untracked items that the scanner will flag as forged.
     * <p>
     * Uses ObjectId instead of UUID for item identity. ObjectId is Mongo's native
     * type so lookups are faster, storage is smaller (12 bytes vs 16), and the
     * creation timestamp is embedded directly in the ID - no separate field needed.
     *
     * @param item   the custom ItemStack to track (must have ItemMeta)
     * @param player the player receiving the item (recorded as original owner)
     * @param itemId your custom item type identifier (e.g., "hyperion")
     * @return the persisted TrackedItem record
     */
    public @NotNull TrackedItem trackItemSync(@NotNull ItemStack item, @NotNull Player player, @NotNull String itemId) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "trackItem called on main thread for itemId: %s, player: %s. This can cause lag spikes. Consider running this asynchronously.".formatted(
                            itemId,
                            player.getName()
                    )
            );

        final ObjectId objectId = new ObjectId();
        final long sequence = trackedItemsDB.incrementAndGetSequence(itemId);

        item.editMeta(meta -> {
            PDC.ID.set(meta, objectId.toHexString());
            PDC.SEQ.set(meta, sequence);
        });

        final TrackedItem trackedItem = new TrackedItem(
                objectId,
                sequence,
                itemId,
                player.getUniqueId(),
                TrackedItemStatus.ACTIVE
        );
        trackedItemsDB.saveSync(trackedItem);
        return trackedItem;
    }

    /**
     * Stamps an existing ItemStack with tracking metadata from a TrackedItemData instance.
     * <p>
     * This will overwrite the existing tracking metadata on the item, so be sure to pass in the correct
     * TrackedItemData that corresponds to the item.
     *
     * @param item     the ItemStack to stamp (must have ItemMeta)
     * @param itemData the TrackedItemData containing the ID and sequence number to stamp onto the item
     */
    public void stampItem(@NotNull ItemStack item, @NotNull TrackedItemData itemData) {
        item.editMeta(meta -> {
            PDC.ID.set(meta, itemData.getId().toHexString());
            PDC.SEQ.set(meta, itemData.getSequenceNumber());
        });
    }


    public @NotNull TrackedItemData createNextTrackedItemDataSync(@NotNull String itemId, @Nullable UUID originalOwner) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "createNextTrackedItemData called on main thread for itemId: %s, originalOwner: %s. This can cause lag spikes. Consider running this asynchronously.".formatted(
                            itemId,
                            originalOwner
                    )
            );

        final long nextSequence = trackedItemsDB.incrementAndGetSequence(itemId);
        final ObjectId nextObjectId = new ObjectId();

        final TrackedItem trackedItem = new TrackedItem(
                nextObjectId,
                nextSequence,
                itemId,
                originalOwner,
                TrackedItemStatus.ACTIVE
        );
        DEBUG_LOGGER.debug(
                DebugSourceImpl.ITEM_DB,
                "Creating new tracked item with ObjectId: %s, sequence: %d, itemId: %s, originalOwner: %s.".formatted(
                        nextObjectId.toHexString(),
                        nextSequence,
                        itemId,
                        originalOwner
                )
        );
        trackedItemsDB.saveSync(trackedItem);

        final var trackedData = new TrackedItemData(nextObjectId, nextSequence);
        DEBUG_LOGGER.debug(
                DebugSourceImpl.ITEM_DB,
                "Created new tracking data " + trackedData + " for itemId: %s, originalOwner: %s.".formatted(
                        itemId,
                        originalOwner
                )
        );
        return trackedData;
    }

    /**
     * Reads tracking data from an item's PersistentDataContainer.
     * <p>
     * This is a pure local read - no database call. Returns empty
     * if the item has no tracking metadata (i.e., not a tracked item).
     * Parses the stored hex string back into an ObjectId.
     */
    public @Nullable TrackedItemData readTrackedItemData(@Nullable ItemStack item) {
        if (item == null || !item.hasItemMeta())
            return null;

        final ItemMeta meta = item.getItemMeta();
        final String hexString = PDC.ID.getString(meta);
        if (hexString == null)
            return null;

        final ObjectId objectId = new ObjectId(hexString);
        final Long sequenceOpt = PDC.SEQ.getLong(meta);
        long sequence = sequenceOpt != null ? sequenceOpt : -1;

        return new TrackedItemData(objectId, sequence);
    }

    @RequiredArgsConstructor
    @Getter
    public enum PDC implements IPDCKey {
        ID("track_id", PersistentDataType.STRING),
        SEQ("track_seq", PersistentDataType.LONG);

        private final String key;
        private final PersistentDataType<?, ?> type;
        private final JavaPlugin instance = PRSkyblock.INSTANCE;
    }
}