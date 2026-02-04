package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.protocol.annotation.MLPListener;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

@MLPListener
public class PlayerBlockSuffocationListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (event.getCause() == EntityDamageEvent.DamageCause.SUFFOCATION
                || event.getCause() == EntityDamageEvent.DamageCause.DROWNING)
            event.setCancelled(true);
    }
}
