package gg.mylittleplanet.skyblock.item.db.task;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.MLPSkyblock;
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

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * This task runs on the main thread. It takes a snapshot of every online player's inventory,
 * then kicks off an async verification task with the collected data.
 * <p>
 * This runs on the main thread so Bukkit API access is safe. The snapshots contain cloned ItemStacks,
 * meaning once they leave this method the data is fully detached from the server and safe to read from any thread.
 */
public class ItemScannerTask extends AbstractTask {

    public ItemScannerTask(@NotNull MLPSkyblock plugin) {
        super(plugin);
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
                new ItemVerificationTask(INSTANCE, snapshots)
        );
    }
}