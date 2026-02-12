package gg.mylittleplanet.skyblock.planet.invite;

import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetInviteListener implements Listener {
    private final PlanetInvitesManager invitesManager = INSTANCE.getPlanetInvitesManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerJoin(MLPPlayerJoinEvent event) {
        final var playerId = event.getPlayer().getPlayerId();
        taskScheduler.schedule(Tasks.async(INSTANCE, ctx ->
                invitesManager.loadInvitesInvolving(playerId)
        ));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerLeave(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        final var sentInvites = invitesManager.getInvitesForSender(playerId);
        final var receivedInvites = invitesManager.getInvitesForRecipient(playerId);

        // checking if the other party of the invite is online before removing from cache,
        // to avoid removing invites that might still be needed for the other player whose still online
        sentInvites.stream()
                .filter(invite -> Bukkit.getPlayer(invite.getRecipientId()) == null)
                .forEach(invitesManager::removeFromCache);
        receivedInvites.stream()
                .filter(invite -> Bukkit.getPlayer(invite.getSenderId()) == null)
                .forEach(invitesManager::removeFromCache);
    }
}
