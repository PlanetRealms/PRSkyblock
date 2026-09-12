package com.planetrealms.skyblock.item.db.task;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.item.db.ItemTracker;
import com.planetrealms.skyblock.item.db.TrackedItemData;
import com.planetrealms.skyblock.item.db.TrackedItemsDB;
import com.planetrealms.skyblock.item.db.TrackedItemStatus;
import com.planetrealms.skyblock.item.db.flagged.FlagReason;
import com.planetrealms.skyblock.item.db.flagged.FlaggedItemDump;
import com.planetrealms.skyblock.item.db.flagged.FlaggedItemDumpsDB;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * This task receives a list of flagged items from the async verification phase and removes them from live player inventories.
 * It must run on the main thread because it modifies Bukkit state (setting inventory slots to null).
 * <p>
 * Before removing, it re-verifies that the item in the slot still matches the flagged ObjectId. Between the snapshot and this callback,
 * the player may have moved, dropped, traded, or otherwise relocated the item. The re-verify prevents us from accidentally deleting the wrong item if slots shifted.
 */
class ItemRemovalTask extends AbstractTask {
    private final @NotNull PRSounds sounds;
    private final @NotNull List<@NotNull FlaggedItem> flaggedItems;
    private final @NotNull ItemTracker itemTracker;
    private final @NotNull TrackedItemsDB trackedItemsDB;
    private final @NotNull FlaggedItemDumpsDB flaggedItemDumpsDB;

    ItemRemovalTask(@NotNull PRSkyblock plugin,
                    @NotNull List<@NotNull FlaggedItem> flaggedItems,
                    @NotNull ItemTracker itemTracker) {
        super(plugin);
        this.sounds = plugin.getSounds();
        this.flaggedItems = flaggedItems;
        this.itemTracker = itemTracker;
        this.trackedItemsDB = plugin.getItemTracker().getTrackedItemsDB();
        this.flaggedItemDumpsDB = plugin.getItemTracker().getFlaggedItemDumpsDB();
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
            final Player player = Bukkit.getPlayer(flaggedItem.playerUuid());

            if (player == null || !player.isOnline()) {
                 /*
                 Player disconnected between verification and removal.
                 The next scan cycle will catch this item if it reappears
                */
                DEBUG_LOGGER.debug(
                        DebugSourceImpl.ITEM_SCANNER,
                        "Player " + flaggedItem.playerUuid() + " is offline, skipping item removal for item "
                                + flaggedItem.itemId().toHexString() + " (reason: " + flaggedItem.reason() + ")"
                );
                continue;
            }

            final ItemStack slotItem = player.getInventory().getItem(flaggedItem.slot());
           /*
             Re-verify: read the tracking data from the live item and confirm
             the ObjectId matches what we flagged. If the slot is now empty,
             holds a different item, or holds an untracked item, we skip it.
            */
            final TrackedItemData currentData = itemTracker.readTrackedItemData(slotItem);

            if (currentData != null && currentData.getId().equals(flaggedItem.itemId())) {

                try {
                    flaggedItemDumpsDB.saveSync(new FlaggedItemDump(
                            currentData.getId(),
                            player.getUniqueId(),
                            flaggedItem.slot(),
                            flaggedItem.reason(),
                            flaggedItem.itemStack()
                    ));
                } catch (Exception ex) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.ITEM_SCANNER,
                            "Failed to save recovery dump for item " + flaggedItem.itemId().toHexString()
                                    + " from " + player.getName() + ". Item will NOT be removed.",
                            ex
                    );
                    continue;
                }

                player.getInventory().setItem(flaggedItem.slot(), null);
                removedCount++;

                if (flaggedItem.reason() == FlagReason.BLACKLISTED)
                    trackedItemsDB.updateStatusSync(flaggedItem.itemId(), TrackedItemStatus.DESTROYED);

                DEBUG_LOGGER.warn(
                        DebugSourceImpl.ITEM_SCANNER,
                        "Removed item " + flaggedItem.itemId().toHexString()
                                + " from " + player.getName()
                                + " (slot " + flaggedItem.slot() + "): " + flaggedItem.reason()
                );

                player.sendMessage(ColorUtils.color(
                        PRMessages.ITEM_REMOVED_BY_SCANNER.get(),
                        Placeholder.parsed("reason", flaggedItem.reason().name())
                ));
                sounds.get("item-removed-by-scanner").play(player);
            } else {
                /*
                 Item moved or was replaced between snapshot and removal.
                 Not an error — just means the player shuffled their inventory.
                 The item still exists somewhere and will be caught next cycle.
                */
                DEBUG_LOGGER.warn(
                        DebugSourceImpl.ITEM_SCANNER,
                        "Slot mismatch for item " + flaggedItem.itemId().toHexString()
                                + " in " + player.getName() + "'s inventory (slot " + flaggedItem.slot()
                                + "): expected ObjectId " + flaggedItem.itemId().toHexString()
                                + ", but found " + (currentData != null ? currentData.getId().toHexString() : "null")
                                + ". Item may have moved. Will retry next scan."
                );
            }
        }

        if (removedCount > 0) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.ITEM_SCANNER,
                    "Completed item removal task. Total items removed: " + removedCount
            );
        }
    }
}
