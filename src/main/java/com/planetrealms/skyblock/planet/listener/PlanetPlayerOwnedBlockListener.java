package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.toolkit.block.event.BlockModifyEvent;
import com.planetrealms.toolkit.block.event.BlockPistonLocationModifyEvent;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlanetPlayerOwnedBlockListener implements Listener {

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    private void remove(Block block) {
        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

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
