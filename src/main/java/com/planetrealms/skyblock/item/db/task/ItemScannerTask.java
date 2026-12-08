package com.planetrealms.skyblock.item.db.task;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.inventory.PlayerInventorySnapshot;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * This task runs on the main thread. It takes a snapshot of every online player's inventory,
 * then kicks off an async verification task with the collected data.
 * <p>
 * This runs on the main thread so Bukkit API access is safe. The snapshots contain cloned ItemStacks,
 * meaning once they leave this method the data is fully detached from the server and safe to read from any thread.
 */
@NotNullByDefault
public class ItemScannerTask extends AbstractTask {
    private final AtomicBoolean cycleInProgress = new AtomicBoolean(false);

    public ItemScannerTask(PRSkyblock plugin) {
        super(plugin);
    }

    @Override
    protected TaskConfiguration createConfiguration() {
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
    public void execute(TaskContext taskContext) {
        if (!cycleInProgress.compareAndSet(false, true)) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.ITEM_SCANNER,
                    "Previous item scan cycle still in progress, skipping this cycle."
            );
            return;
        }

        boolean handedOff = false;
        try {
            final List<PlayerInventorySnapshot> snapshots = new ArrayList<>();

            for (Player player : Bukkit.getOnlinePlayers()) {
                final PlayerInventorySnapshot snapshot = PlayerInventorySnapshot.takeSnapshot(player);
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
                    new ItemVerificationTask(INSTANCE, snapshots, () -> cycleInProgress.set(false))
            );
            handedOff = true;
        } finally {
            if (!handedOff)
                cycleInProgress.set(false);
        }
    }
}