// ============================================================
// FILE: ItemRemovalTask.java
//
// THREADING: SYNC (main thread), ONE-SHOT
//
// This task receives a list of flagged items from the async
// verification phase and removes them from live player inventories.
// It must run on the main thread because it modifies Bukkit state
// (setting inventory slots to null).
//
// Before removing, it re-verifies that the item in the slot still
// matches the flagged ObjectId. Between the snapshot and this
// callback, the player may have moved, dropped, traded, or otherwise
// relocated the item. The re-verify prevents us from accidentally
// deleting the wrong item if slots shifted.
// ============================================================
package gg.mylittleplanet.skyblock.item.db.task;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.item.db.ItemTracker;
import gg.mylittleplanet.skyblock.item.db.TrackedItemData;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class ItemRemovalTask extends AbstractTask {
    private final List<FlaggedItem> flaggedItems;
    private final ItemTracker itemTracker;
    private final Logger logger;

    public ItemRemovalTask(MLPSkyblock plugin, List<FlaggedItem> flaggedItems, ItemTracker itemTracker) {
        super(plugin);
        this.flaggedItems = flaggedItems;
        this.itemTracker = itemTracker;
        this.logger = plugin.getLogger();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(false)
                .repetitions(1L)
                .build();
    }

    /**
     * Iterates through all flagged items, re-verifies each one against
     * the live inventory, and removes confirmed matches.
     * <p>
     * The re-verification step is critical. The time between the async
     * snapshot and this sync callback is non-deterministic — the player
     * could have moved items around, logged out, or even had another
     * plugin modify their inventory. We only remove if the ObjectId
     * at the flagged slot still matches exactly.
     */
    @Override
    public void execute(@NotNull TaskContext taskContext) {
        int removedCount = 0;

        for (FlaggedItem flaggedItem : flaggedItems) {
            Player player = Bukkit.getPlayer(flaggedItem.playerUuid());

            if (player == null || !player.isOnline()) {
                // Player disconnected between verification and removal.
                // The next scan cycle will catch this item if it reappears
                // (e.g., if the player reconnects with it still in inventory).
                logger.fine("[ItemTracker] Skipping removal for offline player: " + flaggedItem.playerUuid());
                continue;
            }

            ItemStack slotItem = player.getInventory().getItem(flaggedItem.slot());

            // Re-verify: read the tracking data from the live item and confirm
            // the ObjectId matches what we flagged. If the slot is now empty,
            // holds a different item, or holds an untracked item, we skip it.
            Optional<TrackedItemData> currentData = itemTracker.readTrackedItemData(slotItem);

            if (currentData.isPresent() && currentData.get().id().equals(flaggedItem.itemId())) {
                player.getInventory().setItem(flaggedItem.slot(), null);
                removedCount++;

                logger.warning("[ItemTracker] Removed item " + flaggedItem.itemId().toHexString()
                        + " from " + player.getName()
                        + " (slot " + flaggedItem.slot() + "): " + flaggedItem.reason());


                player.sendMessage(ColorUtils.color(
                        "<red>[ItemTracker] An item was removed from your inventory: " + flaggedItem.reason()
                ));
            } else {
                // Item moved or was replaced between snapshot and removal.
                // Not an error — just means the player shuffled their inventory.
                // The item still exists somewhere and will be caught next cycle.
                logger.fine("[ItemTracker] Slot mismatch for " + flaggedItem.itemId().toHexString()
                        + " in " + player.getName() + "'s inventory (slot " + flaggedItem.slot()
                        + "), item may have moved. Will retry next scan.");
            }
        }

        if (removedCount > 0) {
            logger.info("[ItemTracker] Removal complete: " + removedCount + " item(s) removed.");
        }
    }
}