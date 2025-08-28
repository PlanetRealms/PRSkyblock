package gg.mylittleplanet.skyblock.planet.crops.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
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

        if (!MLPSkyblock.INSTANCE.getPlanetManager().isPlanetWorld(block.getWorld().getName())) return;

        event.setCancelled(true);
    }
}
