package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.protocol.annotation.MLPListener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

@MLPListener
public class PlayerPrecautionsListener implements Listener {
    
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        final var player = event.getPlayer();
        // when player is teleported to planet he might have temporary invulnerability, but we want to make sure that it is removed after teleportation
        player.setInvulnerable(false);
    }
}
