package gg.mylittleplanet.skyblock.player.fishing.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.fishing.FishCaughtHandler;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartFishingEvent;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerFishingListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true)
    private void onPlayerStartFishing(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.FISHING) return;

        final Player player = event.getPlayer();

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (!new PlayerStartFishingEvent(mlpPlayer, event).callEvent())
            event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    private void onPlayerCaughtFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;

        final Player player = event.getPlayer();

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (!(event.getCaught() instanceof Item item)) return;

        event.setExpToDrop(0); // we handle exp ourselves later
        if (!new PlayerFishingSuccessEvent(mlpPlayer, event, item).callEvent())
            event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onPlayerFishingLoot(PlayerFishingSuccessEvent event) {
        FishCaughtHandler.handleFishCaught(event);
    }
}
