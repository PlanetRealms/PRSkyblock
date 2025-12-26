package gg.mylittleplanet.skyblock.player.fishing.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerBukkitFishingListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true)
    private void onBukkitFishing(PlayerFishEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());

        System.out.println("FISH EVENT = " + event.getState());
        System.out.println("HOOK STATE = " + event.getHook().getState());

        if (mlpPlayer == null) return;
        final var state = event.getState();

        if (state == PlayerFishEvent.State.FISHING) {
            if (!new PlayerThrowFishingHookEvent(mlpPlayer, event).callEvent())
                event.setCancelled(true);
        } else if (state == PlayerFishEvent.State.REEL_IN) {
            
        }

        // FIXME need to run this!!
//        } else if (state == PlayerFishEvent.State.CAUGHT_FISH) {
//            if (!(event.getCaught() instanceof Item item)) return;
//
//            if (!new PlayerFishingSuccessEvent(mlpPlayer, event, item).callEvent())
//                event.setCancelled(true);
//        }
    }
}
