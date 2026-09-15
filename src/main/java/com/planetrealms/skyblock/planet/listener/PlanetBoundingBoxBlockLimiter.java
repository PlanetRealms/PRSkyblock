package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.skyblock.planet.PlanetInstance;
import dev.krakenied.blocktracker.BlockTrackerAPI;
import dev.krakenied.blocktracker.event.BlockChangeEvent;
import lombok.RequiredArgsConstructor;
import org.bukkit.block.Block;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * Limits actions to within planet bounding boxes.
 */
@RequiredArgsConstructor
public class PlanetBoundingBoxBlockLimiter implements Listener {
    private final @NotNull PlanetInstance planetInstance;
    private final Consumer<BlockChangeEvent> blockChangeCallback = this::onBlockChange;

    private void onBlockChange(final BlockChangeEvent event) {
        if (!event.isCancellationSupported()) 
            return;

        final Block block = event.getBlock();

        switch (event.getChangeType()) {
            case CREATED, REMOVED -> {
                if (this.blockNotWithinPlanet(block)) 
                    event.setCancelled(true);
            }

            case MOVED -> {
                final Block destinationBlock = event.getDestinationBlock();

                if (this.blockNotWithinPlanet(block)
                        || destinationBlock == null
                        || this.blockNotWithinPlanet(destinationBlock)) {
                    event.setCancelled(true);
                }
            }
        }
    }

    private boolean blockNotWithinPlanet(final Block block) {
        return !planetInstance.contains(block);
    }
    
    public void register() {
        BlockTrackerAPI.registerBlockChangeCallback(this.blockChangeCallback);
    }

    public void unregister() {
        BlockTrackerAPI.unregisterBlockChangeCallback(this.blockChangeCallback);
    }
}