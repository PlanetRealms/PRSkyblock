package com.planetrealms.skyblock.planet.invite;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlanetInviteListener implements Listener {
    private final PlanetInvitesManager invitesManager = INSTANCE.getPlanetInvitesManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerJoin(PRPlayerJoinEvent event) {
        final var playerId = event.getPlayer().getPlayerId();
        taskScheduler.schedule(Tasks.async(INSTANCE, ctx ->
                invitesManager.loadInvitesInvolvingSync(playerId)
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
