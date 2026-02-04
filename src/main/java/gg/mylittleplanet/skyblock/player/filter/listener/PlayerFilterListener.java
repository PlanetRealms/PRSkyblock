package gg.mylittleplanet.skyblock.player.filter.listener;

import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.filter.PlayerFilter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerFilterListener implements Listener {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerFilter(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final PlayerFilter filter = mlpPlayer.getCurrentFilter();
        if (filter == null) return;

        final Material material = event.getItem().getItemStack().getType();
        if (filter.getFilteredMaterials().contains(material))
            event.setCancelled(true);
    }
}
