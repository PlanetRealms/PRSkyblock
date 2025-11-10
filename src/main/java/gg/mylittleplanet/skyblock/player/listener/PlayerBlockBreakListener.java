package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.block.BlockBreakHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

@MLPListener
public class PlayerBlockBreakListener implements Listener {

    {
        BlockBreakHandler.registerInternalHandler(EventPriority.NORMAL, this::onBlockBreak);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onBlockBreak(BlockBreakEvent event) {
        BlockBreakHandler.handleBlockBreak(event);
    }
}
