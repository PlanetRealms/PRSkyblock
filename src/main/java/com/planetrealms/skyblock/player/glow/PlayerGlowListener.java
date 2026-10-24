package com.planetrealms.skyblock.player.glow;

import com.planetrealms.protocol.annotation.PRListener;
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
        final Player player = prPlayer.getOnlinePlayer();
        if (player == null) return;
        
        manager.refreshActiveGlow(player, prPlayer);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onQuit(PlayerQuitEvent event) {
        manager.removeActiveGlow(event.getPlayer());
    }
}
