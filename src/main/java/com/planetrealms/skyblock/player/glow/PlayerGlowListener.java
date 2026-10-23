package com.planetrealms.skyblock.player.glow;

import com.planetrealms.protocol.annotation.PRListener;
import io.papermc.paper.event.player.PlayerTrackEntityEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerGlowListener implements Listener {
    private final PlayerGlowManager manager = INSTANCE.getPlayerGlowManager();

    @EventHandler(priority = EventPriority.HIGH)
    private void onJoin(PRPlayerJoinEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final Player viewer = prPlayer.getOnlinePlayer();
        if (viewer == null)
            return;

        manager.refreshActiveGlow(viewer, prPlayer.getGlowId());
    }

    /**
     * A join event happens before the player is teleported to their planet.
     * Apply existing glows once Paper actually starts tracking the target,
     * including after server transfers, world changes and view-distance changes.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onTrack(PlayerTrackEntityEvent event) {
        if (!(event.getEntity() instanceof Player target))
            return;

        final Player viewer = event.getPlayer();
        if (target.equals(viewer))
            return;

        final PRPlayer targetData = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
        if (targetData != null)
            manager.refreshActiveGlow(target, targetData.getGlowId());

        manager.showToTrackingViewer(target, viewer);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onQuit(PlayerQuitEvent event) {
        manager.removeActiveGlow(event.getPlayer());
    }
}
