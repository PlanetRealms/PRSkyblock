package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;

/**
 * All XP gain is cancelled in skyblock. We use our own virtual currency system instead of the XP bar.
 * We also have a fallback task timer which resets the XP bar every 2 ticks, just in case players gets XP through some other means.
 */
@MLPListener
public class PlayerXpCancelListener implements Listener {

    static {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.timer(
                MLPSkyblock.INSTANCE,
                2L, 2L,
                ctx -> Bukkit.getOnlinePlayers().forEach(player -> {
                    player.setLevel(0);
                    player.setExp(0);
                })
        ));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onDamage(PlayerExpChangeEvent event) {
        /*
         we completely disable any XP gain in skyblock.
         We handle it all using out own virtual currency, not XP bar
        */
        event.setAmount(0);
    }
}
