package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.entity.death.EntityDeathHandler;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

@MLPListener
public class PlayerKillMobListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onMobKill(EntityDeathEvent event) {
        if (event.getEntity() instanceof Player) return;
        // is run on /kill cmd, and we don't want and need to handle those
        if (event.getDamageSource().getDamageType().equals(DamageType.GENERIC_KILL)) return;

        EntityDeathHandler.handleEntityDeath(event);
    }
}
