package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.toolkit.block.event.BlockModifyEvent;
import gg.mylittleplanet.toolkit.block.event.BlockPistonLocationModifyEvent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDispenseEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Limits actions to within planet bounding boxes.
 */
@MLPListener
public class PlanetBoundingBoxListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onModify(BlockModifyEvent event) {
        final Block block = event.getBlock();
        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        if (!planet.contains(block))
            event.setCancelled(true);

        block.setType(Material.REDSTONE_BLOCK);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onDispense(BlockDispenseEvent event) {
        final Block block = event.getBlock();
        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        if (block.getType() != Material.DISPENSER) return;

        // Use facing to determine the direction for the next block
        final Directional directional = (Directional) block.getBlockData();
        final BlockFace facing = directional.getFacing();
        final Block nextBlock = block.getRelative(facing);

        if (!planet.contains(nextBlock))
            event.setCancelled(true);
    }

    // FIXME in block modify event??
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPiston(BlockPistonLocationModifyEvent event) {
        final Block block = event.getBlock();
        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        final Block toBlock = event.getNewBlock();

        if (!planet.contains(toBlock))
            event.setCancelled(true);
    }

    // FIXME duplicate
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        final Block piston = event.getBlock();
        final World pistonWorld = piston.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(pistonWorld.getName());
        if (planet == null) return;

        final BlockFace direction = event.getDirection();

        final Location newLocation = piston.getLocation().add(
                direction.getModX(),
                direction.getModY(),
                direction.getModZ()
        );

        if (!planet.contains(newLocation.getBlock()))
            event.setCancelled(true);
    }
}
