package com.planetrealms.skyblock.player.filter.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.filter.PlayerFilter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerFilterListener implements Listener {

    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerFilter(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final PlayerFilter filter = prPlayer.getCurrentFilter();
        if (filter == null) return;

        final Material material = event.getItem().getItemStack().getType();
        if (filter.getFilteredMaterials().contains(material))
            event.setCancelled(true);
    }
}
