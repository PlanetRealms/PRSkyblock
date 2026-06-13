package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.toolkit.block.event.BlockModifyEvent;
import com.planetrealms.toolkit.block.event.BlockPistonLocationModifyEvent;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Limits actions to within planet bounding boxes.
 */
@PRListener
public class PlanetBoundingBoxListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onModify(BlockModifyEvent event) {
        if (this.blockNotWithinPlanet(event.getBlock()))
            event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onDispense(BlockDispenseEvent event) {
        final Block block = event.getBlock();
        if (block.getType() != Material.DISPENSER) return;

        // Use facing to determine the direction for the next block
        final Directional directional = (Directional) block.getBlockData();
        final BlockFace facing = directional.getFacing();
        final Block nextBlock = block.getRelative(facing);

        if (this.blockNotWithinPlanet(nextBlock))
            event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPiston(BlockPistonLocationModifyEvent event) {
        final Block toBlock = event.getNewBlock();

        if (this.blockNotWithinPlanet(toBlock))
            event.setCancelled(true);
    }

    private boolean blockNotWithinPlanet(Block block) {
        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return false;

        return !planet.contains(block);
    }
}
