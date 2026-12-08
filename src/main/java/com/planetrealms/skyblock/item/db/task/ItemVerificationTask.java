// ============================================================
// FILE: ItemVerificationTask.java
//
// THREADING: ASYNC (off main thread), ONE-SHOT
//
// This task receives a list of fully detached PlayerInventorySnapshots
// and runs all database checks against them. It never touches the
// Bukkit API directly — all the data it needs was captured in the
// snapshot phase.
//
// Reading PersistentDataContainer from cloned ItemStacks is safe on
// async threads because the clones are plain data objects with no
// ties to the server's tick loop or chunk state. The PDC is part of
// the ItemMeta, which is deep-copied during ItemStack.clone().
//
// Once verification is complete, any flagged items are handed off to
// a sync ItemRemovalTask for safe inventory modification.
//
// Detection categories:
//   1. DUPE       — same ObjectId in multiple slots across any players
//   2. FORGED     — ObjectId on the item doesn't exist in the database
//   3. BLACKLISTED — item status in DB is BLACKLISTED (e.g., post-refund)
//   4. GHOST      — item status in DB is DESTROYED but it still exists
// ============================================================
package com.planetrealms.skyblock.item.db.task;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.item.db.*;
import com.planetrealms.skyblock.item.db.flagged.FlagReason;
import com.planetrealms.skyblock.player.inventory.PlayerInventorySnapshot;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bson.types.ObjectId;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * This task receives a list of fully detached PlayerInventorySnapshots and runs all database checks against them.
 * It never touches the Bukkit API directly — all the data it needs was captured in the snapshot phase.
 * <p>
 * Reading PersistentDataContainer from cloned ItemStacks is safe on async threads because the clones are plain data objects with no ties to the server's tick loop or chunk state.
 * The PDC is part of the ItemMeta, which is deep-copied during ItemStack.clone().
 * <p>
 * Once verification is complete, any flagged items are handed off to a sync ItemRemovalTask for safe inventory modification.
 *
 * @see FlagReason
 */
@NotNullByDefault
class ItemVerificationTask extends AbstractTask {
    private final List<PlayerInventorySnapshot> snapshots;
    private final ItemTracker itemTracker;
    private final TrackedItemsDB trackedItemsDB;
    private final Runnable onCycleComplete;

    ItemVerificationTask(PRSkyblock plugin,
                         List<PlayerInventorySnapshot> snapshots,
                         Runnable onCycleComplete) {
        super(plugin);
        this.snapshots = snapshots;
        this.itemTracker = plugin.getItemTracker();
        this.trackedItemsDB = plugin.getItemTracker().getTrackedItemsDB();
        this.onCycleComplete = onCycleComplete;
    }

    @Override
    protected TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .build();
    }

    /**
     * Iterates through all snapshots, extracts tracking data from cloned items,
     * builds a reverse location map, and runs dupe/forge/status checks against
     * the database. Any problems get collected into a flagged list and handed
     * to a sync removal task.
     */
    @Override
    public void execute(TaskContext taskContext) {
        boolean handedOff = false;
        try {
            /*
             Step 1: Extract all tracked item locations from the snapshots.
             Maps each item ObjectId to every physical location it was found at.
             A legitimate item should appear in exactly one location server-wide.
            */
            final Map<ObjectId, List<ItemData>> trackedItems = new HashMap<>();

            for (PlayerInventorySnapshot snapshot : snapshots) {
                final UUID playerId = snapshot.playerId();
                final List<@Nullable ItemStack> contents = snapshot.contents();

                for (int slot = 0; slot < contents.size(); slot++) {
                    final ItemStack item = contents.get(slot);
                    if (item == null) continue;

                    // Safe to read PDC here — the ItemStack is a clone, fully detached
                    // from the server. No main thread dependency.
                    final TrackedItemData data = itemTracker.readTrackedItemData(item);
                    if (data == null) continue;

                    final ObjectId itemId = data.getId();
                    trackedItems.computeIfAbsent(itemId, _ -> new ArrayList<>())
                            .add(new ItemData(playerId, slot, item));
                }
            }

            if (trackedItems.isEmpty())
                return;

            // Step 2: Check each tracked item for problems.
            final List<FlaggedItem> flagged = new ArrayList<>();
            final Map<ObjectId, ItemData> singleInstances = new HashMap<>();

            for (Map.Entry<ObjectId, List<ItemData>> entry : trackedItems.entrySet()) {
                final ObjectId itemId = entry.getKey();
                final List<ItemData> items = entry.getValue();

                /*
                 Dupe check: same ObjectId in more than one slot across all inventories.
                 We flag ALL instances — including the potential "original". This is the
                 safest default since we can't reliably determine which copy is real.
                 A softer policy (keep the DB owner's copy) can be added later.
                */
                if (items.size() > 1) {
                    for (ItemData itemData : items) {
                        flagged.add(new FlaggedItem(
                                itemData.playerId, itemData.slot, itemId, itemData.itemStack,
                                FlagReason.DUPLICATE
                        ));
                    }
                } else {
                    singleInstances.put(itemId, items.getFirst());
                }
            }

            /*
             Single instances — validate against the database in one batched query.
             This is blocking I/O, which is why this task runs async.
            */
            if (!singleInstances.isEmpty()) {
                final Map<ObjectId, TrackedItem> recordsById = trackedItemsDB.findByIdsSync(singleInstances.keySet());
                for (Map.Entry<ObjectId, ItemData> entry : singleInstances.entrySet()) {
                    final ObjectId itemId = entry.getKey();
                    final ItemData itemData = entry.getValue();
                    final TrackedItem record = recordsById.get(itemId);

                    if (record == null) {
                        flagged.add(new FlaggedItem(
                                itemData.playerId, itemData.slot, itemId, itemData.itemStack,
                                FlagReason.NOT_FOUND_ON_DB
                        ));
                    } else if (record.getStatus() == TrackedItemStatus.BLACKLISTED) {
                        flagged.add(new FlaggedItem(
                                itemData.playerId, itemData.slot, itemId, itemData.itemStack,
                                FlagReason.BLACKLISTED
                        ));
                    } else if (record.getStatus() == TrackedItemStatus.DESTROYED) {
                        flagged.add(new FlaggedItem(
                                itemData.playerId, itemData.slot, itemId, itemData.itemStack,
                                FlagReason.GHOST
                        ));
                    }
                    // ACTIVE = legitimate, no action needed.
                }
            }

            if (flagged.isEmpty())
                return;

            DEBUG_LOGGER.warn(
                    DebugSourceImpl.ITEM_SCANNER,
                    "Flagged " + flagged.size() + " item(s) for removal, dispatching removal task."
            );

            // Hand off to sync removal — inventory modification must happen on the main thread.
            INSTANCE.getTaskScheduler().schedule(new ItemRemovalTask(INSTANCE, flagged, itemTracker, onCycleComplete));
            handedOff = true;
        } finally {
            if (!handedOff)
                onCycleComplete.run();
        }
    }

    /**
     * A tracked item's physical location within a snapshot
     */
    private record ItemData(UUID playerId, int slot, ItemStack itemStack) {
    }
}