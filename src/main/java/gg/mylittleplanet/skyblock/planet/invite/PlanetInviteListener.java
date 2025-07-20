package gg.mylittleplanet.skyblock.planet.invite;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

@MLPListener
public class PlanetInviteListener implements Listener {
    private final PlanetInvitesManager invitesManager = MLPSkyblock.INSTANCE.getPlanetInvitesManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlayerJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        invitesManager.loadInvitesForRecipient(player.getUniqueId());
    }

    @EventHandler
    private void onPlayerLeave(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        invitesManager.unCacheInvitesForPlayer(player.getUniqueId());
    }
}
