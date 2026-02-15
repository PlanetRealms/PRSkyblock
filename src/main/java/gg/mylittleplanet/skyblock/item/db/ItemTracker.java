package gg.mylittleplanet.skyblock.item.db;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;

@Getter
public class ItemTracker {
    private final TrackedItemsDB trackedItemsDB;

    public ItemTracker(TrackedItemsDB trackedItemsDB) {
        this.trackedItemsDB = trackedItemsDB;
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
    public TrackedItem trackItem(ItemStack item, Player player, String itemId) {
        ObjectId objectId = new ObjectId();
        long sequence = trackedItemsDB.getNextSequence(itemId);  // Pass itemId here

        item.editMeta(meta -> {
            PDC.ID.set(meta, objectId.toHexString());
            PDC.SEQ.set(meta, sequence);
        });

        TrackedItem trackedItem = new TrackedItem(
                objectId,
                sequence,
                itemId,
                player.getUniqueId(),
                TrackedItemStatus.ACTIVE
        );
        trackedItemsDB.save(trackedItem);
        return trackedItem;
    }


    /**
     * Reads tracking data from an item's PersistentDataContainer.
     * <p>
     * This is a pure local read - no database call. Returns empty
     * if the item has no tracking metadata (i.e., not a tracked item).
     * Parses the stored hex string back into an ObjectId.
     */
    public Optional<TrackedItemData> readTrackedItemData(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return Optional.empty();
        }

        final ItemMeta meta = item.getItemMeta();
        if (!PDC.ID.has(meta)) {
            return Optional.empty();
        }

        String hexString = PDC.ID.getString(meta);
        ObjectId objectId = new ObjectId(hexString);
        Long sequenceOpt = PDC.SEQ.getLong(meta);
        long sequence = sequenceOpt != null ? sequenceOpt : -1;

        return Optional.of(new TrackedItemData(objectId, sequence));
    }

    @RequiredArgsConstructor
    @Getter
    public enum PDC implements IPDCKey {
        ID("track_id", PersistentDataType.STRING),
        SEQ("track_seq", PersistentDataType.LONG);

        private final String key;
        private final PersistentDataType<?, ?> type;
        private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    }
}