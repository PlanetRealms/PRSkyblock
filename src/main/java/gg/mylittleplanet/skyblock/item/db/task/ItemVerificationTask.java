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
package gg.mylittleplanet.skyblock.item.db.task;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.item.db.*;
import gg.mylittleplanet.skyblock.player.inventory.PlayerInventorySnapshot;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bson.types.ObjectId;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.logging.Logger;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ItemVerificationTask extends AbstractTask {
    private final List<PlayerInventorySnapshot> snapshots;
    private final ItemTracker itemTracker;
    private final TrackedItemsDB trackedItemsDB;
    private final Logger logger;

    public ItemVerificationTask(MLPSkyblock plugin, List<PlayerInventorySnapshot> snapshots,
                                ItemTracker itemTracker, TrackedItemsDB trackedItemsDB) {
        super(plugin);
        this.snapshots = snapshots;
        this.itemTracker = itemTracker;
        this.trackedItemsDB = trackedItemsDB;
        this.logger = plugin.getLogger();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .repetitions(1L)
                .build();
    }

    /**
     * Iterates through all snapshots, extracts tracking data from cloned items,
     * builds a reverse location map, and runs dupe/forge/status checks against
     * the database. Any problems get collected into a flagged list and handed
     * to a sync removal task.
     */
    @Override
    public void execute(@NotNull TaskContext taskContext) {
        // Step 1: Extract all tracked item locations from the snapshots.
        // Maps each item ObjectId to every physical location it was found at.
        // A legitimate item should appear in exactly one location server-wide.
        Map<ObjectId, List<ItemLocation>> itemLocations = new HashMap<>();

        for (PlayerInventorySnapshot snapshot : snapshots) {
            UUID playerUuid = snapshot.playerId();
            List<ItemStack> contents = snapshot.contents();

            for (int slot = 0; slot < contents.size(); slot++) {
                ItemStack item = contents.get(slot);
                if (item == null) {
                    continue;
                }

                // Safe to read PDC here — the ItemStack is a clone, fully detached
                // from the server. No main thread dependency.
                Optional<TrackedItemData> data = itemTracker.readTrackedItemData(item);
                if (data.isPresent()) {
                    ObjectId itemId = data.get().id();
                    itemLocations.computeIfAbsent(itemId, k -> new ArrayList<>())
                            .add(new ItemLocation(playerUuid, slot));
                }
            }
        }

        if (itemLocations.isEmpty()) {
            return;
        }

        // Step 2: Check each tracked item for problems.
        List<FlaggedItem> flagged = new ArrayList<>();

        for (Map.Entry<ObjectId, List<ItemLocation>> entry : itemLocations.entrySet()) {
            ObjectId itemId = entry.getKey();
            List<ItemLocation> locations = entry.getValue();

            // Dupe check: same ObjectId in more than one slot across all inventories.
            // We flag ALL instances — including the potential "original". This is the
            // safest default since we can't reliably determine which copy is real.
            // A softer policy (keep the DB owner's copy) can be added later.
            if (locations.size() > 1) {
                for (ItemLocation location : locations) {
                    flagged.add(new FlaggedItem(
                            location.playerUuid(), location.slot(), itemId,
                            "Duplicate ObjectId detected across " + locations.size() + " locations"
                    ));
                }
                continue;
            }

            // Single instance — validate against the database.
            // This is blocking I/O, which is why this task runs async.
            TrackedItem record = trackedItemsDB.findById(itemId);
            ItemLocation location = locations.getFirst();

            if (record == null) {
                flagged.add(new FlaggedItem(
                        location.playerUuid(), location.slot(), itemId,
                        "ObjectId not found in database (forged)"
                ));
            } else if (record.getStatus() == TrackedItemStatus.BLACKLISTED) {
                flagged.add(new FlaggedItem(
                        location.playerUuid(), location.slot(), itemId,
                        "Item is blacklisted"
                ));
                // Mark as destroyed now — we're about to remove it in the next phase.
                trackedItemsDB.updateStatus(itemId, TrackedItemStatus.DESTROYED);
            } else if (record.getStatus() == TrackedItemStatus.DESTROYED) {
                flagged.add(new FlaggedItem(
                        location.playerUuid(), location.slot(), itemId,
                        "Item was previously destroyed but still exists"
                ));
            }
            // ACTIVE = legitimate, no action needed.
        }

        if (flagged.isEmpty()) {
            return;
        }

        logger.info("[ItemTracker] Flagged " + flagged.size() + " item(s), dispatching removal task.");

        // Hand off to sync removal — inventory modification must happen on the main thread.
        INSTANCE.getTaskScheduler().schedule(new ItemRemovalTask(INSTANCE, flagged, itemTracker));
    }

    /** A tracked item's physical location within a snapshot */
    private record ItemLocation(UUID playerUuid, int slot) {}
}