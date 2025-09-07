package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.PistonMoveReaction;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.world.StructureGrowEvent;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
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
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        final Block block = event.getBlock();
        if (event.getTo() != block.getType()) {
            this.remove(block);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExplode(BlockExplodeEvent event) {
        event.blockList().forEach(this::remove);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        event.blockList().forEach(this::remove);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBurn(BlockBurnEvent event) {
        this.remove(event.getBlock());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPiston(BlockPistonExtendEvent event) {
        onPiston(event.getBlocks(), event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPiston(BlockPistonRetractEvent event) {
        onPiston(event.getBlocks(), event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFade(BlockFadeEvent event) {
        final Block block = event.getBlock();

        if (block.getType() == Material.FIRE) return;
        if (event.getNewState().getType() != block.getType())
            this.remove(block);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onStructure(StructureGrowEvent event) {
        event.getBlocks().stream()
                .map(BlockState::getBlock)
                .forEach(this::remove);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFertilize(BlockFertilizeEvent event) {
        event.getBlocks().stream()
                .map(BlockState::getBlock)
                .forEach(this::remove);
    }

    private void onPiston(List<Block> blocks, BlockPistonEvent bukkitEvent) {
        final World blockWorld = bukkitEvent.getBlock().getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        final BlockFace direction = bukkitEvent.getDirection();
        blocks.forEach(block -> {
            final PistonMoveReaction reaction = block.getPistonMoveReaction();
            if (reaction == PistonMoveReaction.BREAK) {
                planet.removePlayerOwnedBlock(block);
                return;
            }

            final Block destinationBlock = block.getRelative(direction);
            if (destinationBlock.equals(block)) return;

            planet.removePlayerOwnedBlock(block);
            planet.addPlayerOwnedBlock(destinationBlock);
        });
    }
}
