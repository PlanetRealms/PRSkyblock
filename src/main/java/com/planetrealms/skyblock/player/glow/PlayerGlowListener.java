package com.planetrealms.skyblock.player.glow;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import org.bukkit.Bukkit;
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

        this.synchronizeSelection(viewer, data.getGlowId());

        for (Player target : Bukkit.getOnlinePlayers()) {
            if (target.equals(viewer)) continue;

            final PRPlayer targetData = PRSkyblock.INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
            if (targetData != null)
                this.synchronizeSelection(target, targetData.getGlowId());

            final PlayerGlowManager.AnimationState state = activeGlows.get(target.getUniqueId());
            if (state != null && state.color != null)
                this.setForViewer(target, viewer, state.color);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onQuit(PlayerQuitEvent event) {
        if (activeGlows.remove(player.getUniqueId()) != null)
            this.unsetForViewers(player);
    }
}
