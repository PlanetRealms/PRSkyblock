package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.toolkit.block.event.BlockModifyEvent;
import gg.mylittleplanet.toolkit.block.event.BlockPistonLocationModifyEvent;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetPlayerOwnedBlockListener implements Listener {

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    private void remove(Block block) {
        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        System.out.println("REMOVE PLAYER OWNED BLOCK: " + block.getType() + " at " + block.getLocation());
        if (planet.getPlayerOwnedBlocks().contains(block))
            planet.removePlayerOwnedBlock(block);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onModify(BlockModifyEvent event) {
        final Block block = event.getBlock();
        this.remove(block);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExplode(BlockPistonLocationModifyEvent event) {
        final Block block = event.getBlock();
        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        final Block destinationBlock = event.getNewBlock();
        if (destinationBlock.equals(block)) return;

        planet.removePlayerOwnedBlock(block);
        planet.addPlayerOwnedBlock(destinationBlock);
    }
}
