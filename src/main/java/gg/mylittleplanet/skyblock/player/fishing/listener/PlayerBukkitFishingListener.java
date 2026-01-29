package gg.mylittleplanet.skyblock.player.fishing.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstanceManager;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingReelInEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerBukkitFishingListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final FishHookInstanceManager fishHookManager = INSTANCE.getFishHookInstanceManager();

    @EventHandler(ignoreCancelled = true)
    private void onBukkitFishing(PlayerFishEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());

        System.out.println("FISH EVENT = " + event.getState());
        System.out.println("HOOK STATE = " + event.getHook().getState());

        if (mlpPlayer == null) return;
        final var state = event.getState();
        final var hook = event.getHook();

        if (state == PlayerFishEvent.State.FISHING) {
            if (!new PlayerThrowFishingHookEvent(mlpPlayer, event).callEvent()) {
                event.setCancelled(true);
                return;
            }

            return;
        } else if (state == PlayerFishEvent.State.REEL_IN) {
            final FishHookInstance fishHookInstance = fishHookManager.get(hook.getUniqueId());
            if (fishHookInstance == null) {
                System.out.println("HOOK INSTANCE NULL ON REEL IN");
                return;
            }
            if (!new PlayerFishingReelInEvent(mlpPlayer, fishHookInstance).callEvent()) {
                event.setCancelled(true);
                return;
            }
        } else event.setCancelled(true);

        fishHookManager.remove(hook.getUniqueId());
        // FIXME maybe also kill the hook entity?
    }
}
