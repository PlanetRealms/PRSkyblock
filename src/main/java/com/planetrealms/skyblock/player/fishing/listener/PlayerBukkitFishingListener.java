package com.planetrealms.skyblock.player.fishing.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.fishing.FishHookInstance;
import com.planetrealms.skyblock.player.fishing.FishHookInstanceManager;
import com.planetrealms.skyblock.player.fishing.event.PlayerFishingReelInEvent;
import com.planetrealms.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerFishEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerBukkitFishingListener implements Listener {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final FishHookInstanceManager fishHookManager = INSTANCE.getFishHookInstanceManager();

    @EventHandler(ignoreCancelled = true)
    private void onBukkitFishing(PlayerFishEvent event) {
        final Player player = event.getPlayer();
        final PRPlayer prPlayer = playerManager.getFromCache(player.getUniqueId());

        if (prPlayer == null) return;
        final var state = event.getState();
        final var hook = event.getHook();

        if (state == PlayerFishEvent.State.CAUGHT_ENTITY) 
            return;

        if (state == PlayerFishEvent.State.FISHING) {
            if (!new PlayerThrowFishingHookEvent(prPlayer, event).callEvent()) {
                event.setCancelled(true);
                return;
            }

            return;
        } else if (state == PlayerFishEvent.State.REEL_IN) {
            final FishHookInstance fishHookInstance = fishHookManager.get(hook.getUniqueId());
            if (fishHookInstance == null)
                return;

            if (!new PlayerFishingReelInEvent(prPlayer, fishHookInstance).callEvent()) {
                event.setCancelled(true);
                return;
            }
        } else if (state != PlayerFishEvent.State.IN_GROUND) 
            event.setCancelled(true);
        
        fishHookManager.remove(hook.getUniqueId());
    }
}
