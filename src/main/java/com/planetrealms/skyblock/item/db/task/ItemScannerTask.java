package com.planetrealms.skyblock.item.db.task;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.item.db.ItemTracker;
import com.planetrealms.skyblock.player.inventory.PlayerInventorySnapshot;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * This task runs on the main thread. It takes a snapshot of every online player's inventory,
 * then kicks off an async verification task with the collected data.
 * <p>
 * This runs on the main thread so Bukkit API access is safe. The snapshots contain cloned ItemStacks,
 * meaning once they leave this method the data is fully detached from the server and safe to read from any thread.
 */
public class ItemScannerTask extends AbstractTask {

    private final ItemTracker itemTracker;

    public ItemScannerTask(@NotNull PRSkyblock plugin) {
        super(plugin);
        this.itemTracker = plugin.getItemTracker();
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
        final List<PlayerInventorySnapshot> snapshots = new ArrayList<>();

        for (Player player : Bukkit.getOnlinePlayers()) {
            final PlayerInventorySnapshot snapshot = PlayerInventorySnapshot.takeSnapshot(player, itemTracker);
            if (snapshot.hasTrackedItems())
                snapshots.add(snapshot);
        }

        if (snapshots.isEmpty())
            return;

        DEBUG_LOGGER.debug(
                DebugSourceImpl.ITEM_SCANNER,
                "Scanned " + snapshots.size() + " player(s), dispatching verification task."
        );

        /*
         Hand off to async verification — the snapshots are self-contained
         cloned data, so the async task has no Bukkit thread dependencies.
        */
        INSTANCE.getTaskScheduler().schedule(
                new ItemVerificationTask(INSTANCE, snapshots)
        );
    }
}