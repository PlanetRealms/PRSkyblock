package gg.mylittleplanet.skyblock.player.fishing.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartFishingEvent;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerLavaFishingListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onStartLavaFishing(PlayerStartFishingEvent event) {
        final var fishHookInstance = event.getFishHookInstance();
        final var hook = fishHookInstance.getFishHook();
        hook.setFireTicks(0);
        hook.setWaitTime(Integer.MAX_VALUE);
        fishHookInstance.getTaskScheduler().schedule(
                new FishingFloatHookTask(
                        INSTANCE,
                        fishHookInstance,
                        event.getLiquidType(),
                        event.getMinWaitTicks(),
                        event.getMaxWaitTicks()
                )
        );
    }
}
