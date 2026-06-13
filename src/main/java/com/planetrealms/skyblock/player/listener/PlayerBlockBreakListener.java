package com.planetrealms.skyblock.player.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.block.BlockBreakHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
@PRListener
public class PlayerBlockBreakListener implements Listener {

    {
        BlockBreakHandler.registerInternalHandler(EventPriority.NORMAL, this::onBlockBreak);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onBlockBreak(BlockBreakEvent event) {
        BlockBreakHandler.handleBlockBreak(event);
    }
}
