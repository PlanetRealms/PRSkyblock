package com.planetrealms.skyblock.player.listener;

import com.planetrealms.protocol.annotation.PRListener;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

@PRListener
public class PlayerBlockSuffocationListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (event.getCause() == EntityDamageEvent.DamageCause.SUFFOCATION
                || event.getCause() == EntityDamageEvent.DamageCause.DROWNING)
            event.setCancelled(true);
    }
}
