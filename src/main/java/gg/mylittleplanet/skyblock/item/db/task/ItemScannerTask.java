package gg.mylittleplanet.skyblock.item.db.task;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.item.db.ItemTracker;
import gg.mylittleplanet.skyblock.item.db.TrackedItemsDB;
import gg.mylittleplanet.skyblock.player.inventory.PlayerInventorySnapshot;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// ============================================================
// FILE: ItemScannerTask.java
//
// THREADING: SYNC (main thread), REPEATING
//
// This is the entry point of the scan pipeline and the only task
// that gets registered externally (e.g. in your plugin's onEnable).
// It runs on the main thread because it needs to access live Player
// objects and trigger PlayerInventorySnapshot.takeSnapshot(), which
// internally clones each player's inventory contents.
//
// Once snapshots are collected, it hands them off to an async
// ItemVerificationTask for database checks. This task never touches
// the database itself — it only reads Bukkit state and delegates.
//
// Data flow:
//   ItemScannerTask (sync, repeating)
//     -> ItemVerificationTask (async, one-shot)
//       -> ItemRemovalTask (sync, one-shot)
// ============================================================
public class ItemScannerTask extends AbstractTask {
    private final MLPSkyblock plugin;
    private final ItemTracker itemTracker;
    private final TrackedItemsDB trackedItemsDB;
    private final Logger logger;

    public ItemScannerTask(MLPSkyblock plugin, ItemTracker itemTracker) {
        super(plugin);
        this.plugin = plugin;
        this.itemTracker = itemTracker;
        this.trackedItemsDB = itemTracker.getTrackedItemsDB();
        this.logger = plugin.getLogger();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(false)
                .interval(2L)
                .timeUnit(CustomTimeUnit.SECONDS)
                .build();
    }

    /**
     * Takes a snapshot of every online player's inventory, then kicks off
     * an async verification task with the collected data.
     * <p>
     * This runs on the main thread so Bukkit API access is safe.
     * The snapshots contain cloned ItemStacks, meaning once they leave
     * this method the data is fully detached from the server and safe
     * to read from any thread.
     */
    @Override
    public void execute(@NotNull TaskContext taskContext) {
        List<PlayerInventorySnapshot> snapshots = new ArrayList<>();

        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerInventorySnapshot snapshot = PlayerInventorySnapshot.takeSnapshot(player);
            snapshots.add(snapshot);
        }

        if (snapshots.isEmpty()) {
            return;
        }

        logger.fine("[ItemTracker] Scanned " + snapshots.size() + " player(s), dispatching verification task.");

        // Hand off to async verification — the snapshots are self-contained
        // cloned data, so the async task has no Bukkit thread dependencies.
        INSTANCE.getTaskScheduler().schedule(
                new ItemVerificationTask(plugin, snapshots, itemTracker, trackedItemsDB)
        );
    }
}