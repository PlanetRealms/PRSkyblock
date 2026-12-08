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
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.toolkit.task.*;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
    private final @NotNull TaskScheduler taskScheduler = PRSkyblock.INSTANCE.getTaskScheduler();
    private final @NotNull Runnable onCycleComplete;

    ItemRemovalTask(@NotNull PRSkyblock plugin,
                    @NotNull List<@NotNull FlaggedItem> flaggedItems,
                    @NotNull ItemTracker itemTracker,
                    @NotNull Runnable onCycleComplete) {
        super(plugin);
        this.sounds = plugin.getSounds();
        this.flaggedItems = flaggedItems;
        this.itemTracker = itemTracker;
        this.trackedItemsDB = plugin.getItemTracker().getTrackedItemsDB();
        this.flaggedItemDumpsDB = plugin.getItemTracker().getFlaggedItemDumpsDB();
        this.onCycleComplete = onCycleComplete;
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
     * the live inventory, and removes confirmed matches atomically on the main thread
     * before persisting recovery dumps asynchronously.
     * <p>
     * Removing on the main thread immediately prevents a subsequent scan from
     * re-flagging the same slot before DB writes complete, and avoids clearing
     * a different item if slots shift during async DB I/O. If a dump fails to save,
     * the removed item is returned to the player.
     */
    @Override
    public void execute(@NotNull TaskContext taskContext) {
        boolean handedOff = false;
        try {
            final List<RemovedItem> removedItems = new ArrayList<>();

            for (FlaggedItem flaggedItem : flaggedItems) {
                final Player player = Bukkit.getPlayer(flaggedItem.playerId());
                if (player == null) {
                    DEBUG_LOGGER.warn(
                            DebugSourceImpl.ITEM_SCANNER,
                            "Player " + flaggedItem.playerId() + " not found for flagged item " + flaggedItem.itemId().toHexString()
                                    + " in slot " + flaggedItem.slot() + ". Item will NOT be removed."
                    );
                    continue;
                }

                final ItemStack slotItem = player.getInventory().getItem(flaggedItem.slot());
                if (slotItem == null) {
                    DEBUG_LOGGER.warn(
                            DebugSourceImpl.ITEM_SCANNER,
                            "Slot " + flaggedItem.slot() + " is empty for player " + player.getName()
                                    + " when trying to remove flagged item " + flaggedItem.itemId().toHexString()
                                    + ". Item will NOT be removed."
                    );
                    continue;
                }

                /*
                 Re-verify on the live inventory item: confirm the ObjectId still matches
                 what we flagged before mutating the slot.
                */
                final TrackedItemData currentData = itemTracker.readTrackedItemData(slotItem);
                if (currentData == null || !currentData.getId().equals(flaggedItem.itemId())) {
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
                    continue;
                }

                final ItemStack removedCopy = slotItem.clone();
                player.getInventory().setItem(flaggedItem.slot(), null);
                removedItems.add(new RemovedItem(
                        flaggedItem,
                        removedCopy,
                        player.getName(),
                        INSTANCE.getPlayerManager().get(player)
                ));
            }

            if (removedItems.isEmpty())
                return;

            taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
                boolean syncCallbackScheduled = false;
                try {
                    final List<RemovedItem> persisted = new ArrayList<>();
                    final List<RemovedItem> failedToPersist = new ArrayList<>();

                    for (RemovedItem removed : removedItems) {
                        final FlaggedItem flaggedItem = removed.flaggedItem();
                        try {
                            flaggedItemDumpsDB.saveSync(new FlaggedItemDump(
                                    flaggedItem.itemId(),
                                    flaggedItem.playerId(),
                                    flaggedItem.slot(),
                                    flaggedItem.reason(),
                                    removed.removedStack()
                            ));
                        } catch (Exception ex) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.ITEM_SCANNER,
                                    "Failed to save recovery dump for item " + flaggedItem.itemId().toHexString()
                                            + " from " + removed.playerName() + ". Restoring item to player.",
                                    ex
                            );
                            failedToPersist.add(removed);
                            continue;
                        }

                        if (flaggedItem.reason() == FlagReason.BLACKLISTED)
                            trackedItemsDB.updateStatusSync(flaggedItem.itemId(), TrackedItemStatus.DESTROYED);

                        persisted.add(removed);
                        DEBUG_LOGGER.warn(
                                DebugSourceImpl.ITEM_SCANNER,
                                "Removed item " + flaggedItem.itemId().toHexString()
                                        + " from " + removed.playerName()
                                        + " (slot " + flaggedItem.slot() + "): " + flaggedItem.reason()
                        );
                    }

                    if (!persisted.isEmpty()) {
                        DEBUG_LOGGER.debug(
                                DebugSourceImpl.ITEM_SCANNER,
                                "Completed item removal task. Total items removed: " + persisted.size()
                        );
                    }

                    taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                        try {
                            for (RemovedItem removed : persisted) {
                                final Player player = Bukkit.getPlayer(removed.flaggedItem().playerId());
                                if (player == null) continue;

                                player.sendMessage(ColorUtils.color(
                                        PRMessages.ITEM_REMOVED_BY_SCANNER.get(),
                                        Placeholder.parsed("reason", removed.flaggedItem().reason().name())
                                ));
                                sounds.get("item-removed-by-scanner").play(player);
                            }

                            for (RemovedItem failed : failedToPersist) {
                                final PRPlayer recipient = failed.prPlayer() != null
                                        ? failed.prPlayer()
                                        : INSTANCE.getPlayerManager().get(failed.flaggedItem().playerId(), false);
                                if (recipient != null) {
                                    PlayerItemDelivery.deliver(recipient, List.of(failed.removedStack()));
                                } else {
                                    final Player player = Bukkit.getPlayer(failed.flaggedItem().playerId());
                                    if (player != null) {
                                        player.getInventory().addItem(failed.removedStack());
                                    } else {
                                        DEBUG_LOGGER.error(
                                                DebugSourceImpl.ITEM_SCANNER,
                                                "Unable to restore item " + failed.flaggedItem().itemId().toHexString()
                                                        + " to offline player " + failed.playerName() + " after dump save failure."
                                        );
                                    }
                                }
                            }
                        } finally {
                            onCycleComplete.run();
                        }
                    }));
                    syncCallbackScheduled = true;
                } finally {
                    if (!syncCallbackScheduled)
                        onCycleComplete.run();
                }
            }));
            handedOff = true;
        } finally {
            if (!handedOff)
                onCycleComplete.run();
        }
    }

    private record RemovedItem(
            @NotNull FlaggedItem flaggedItem,
            @NotNull ItemStack removedStack,
            @NotNull String playerName,
            @Nullable PRPlayer prPlayer
    ) {
    }
}
