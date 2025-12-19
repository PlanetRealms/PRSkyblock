package gg.mylittleplanet.skyblock.player.fishing.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartLavaFishingEvent;
import gg.mylittleplanet.skyblock.player.fishing.task.LavaFishingFloatHookTask;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerLavaFishingListener implements Listener {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onStartLavaFishing(PlayerStartLavaFishingEvent event) {
        final var hook = event.getHook();
        hook.setFireTicks(0);
        taskScheduler.schedule(new LavaFishingFloatHookTask(INSTANCE, hook, event.getCarrier()));
    }
}
