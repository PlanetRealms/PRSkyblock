package gg.mylittleplanet.skyblock.planet.crops.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.toolkit.utils.UUIDUtils;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockGrowEvent;

@MLPListener
public class PlanetCropsBukkitListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onCropGrow(BlockGrowEvent event) {
        final Block block = event.getBlock();

        // every planet is a world with a UUID name
        // so we know this is a planet world if the world name is a valid UUID
        if (!UUIDUtils.isValidUUID(block.getWorld().getName())) return;

        event.setCancelled(true);
    }
}
