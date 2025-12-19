package gg.mylittleplanet.skyblock.player.fishing.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartLavaFishingEvent;
import gg.mylittleplanet.skyblock.player.fishing.task.LavaFishingFloatHookTask;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import org.bukkit.entity.FishHook;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerLavaFishingListener implements Listener {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onStartLavaFishing(PlayerStartLavaFishingEvent event) {
        taskScheduler.schedule(new LavaFishingFloatHookTask(INSTANCE, event.getHook(), event.getCarrier()));
    }


    @EventHandler(priority = EventPriority.HIGHEST)
    public void onFishHookCombust(EntityCombustEvent event) {
        if (event.getEntity() instanceof FishHook) {
            System.out.println("FISH HOOK COMBUST");
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof FishHook) {
            System.out.println("FISH HOOK DAMAGE");
            event.setCancelled(true);
        }
    }
}
