package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.toolkit.blocktracker.BlockTrackerAPI;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeEvent;
import lombok.RequiredArgsConstructor;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * Tracks player-owned blocks within a planet instance.
 */
@RequiredArgsConstructor
public class PlanetPlayerOwnedBlockTracker {
    private final @NotNull PlanetInstance planetInstance;
    private final Consumer<BlockChangeEvent> blockChangedCallback = this::onBlockChanged;

    private void onBlockChanged(final @NotNull BlockChangeEvent event) {
        final Block block = event.getBlock();
        if (!planetInstance.contains(block)) return;

        switch (event.getChangeType()) {
            case CREATED -> planetInstance.addPlayerOwnedBlock(block);
            case REMOVED -> planetInstance.removePlayerOwnedBlock(block);
            case MOVED -> {
                planetInstance.removePlayerOwnedBlock(block);

                final Block destinationBlock = event.getDestinationBlock();
                if (destinationBlock == null || destinationBlock.equals(block))
                    return;

                planetInstance.addPlayerOwnedBlock(destinationBlock);
            }
        }
    }

    public void register() {
        BlockTrackerAPI.registerTrackedBlockChangedCallback(this.blockChangedCallback);
    }

    public void unregister() {
        BlockTrackerAPI.unregisterTrackedBlockChangedCallback(this.blockChangedCallback);
    }
}
