package gg.mylittleplanet.skyblock.planet.invite;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.event.PlanetShutdownEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetInviteListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetInvitesManager invitesManager = INSTANCE.getPlanetInvitesManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();
        invitesManager.loadInvitesForRecipient(player.getUniqueId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onPlayerLeave(PlanetShutdownEvent event) {
        invitesManager.removeFromCache(event.getPlanetInstance().getPlanetData().getPlanetId());
    }

    // needs to be lower priority than the one listener where we remove the player from the cache
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerLeave(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 100, ctx -> {
            final MLPPlayer mlpPlayer = playerManager.get(playerId);
            final UUID planetId = planetManager.getPlanetIdForPlayer(mlpPlayer);
            // this is done in case the player has some invites loaded here but the planet is not loaded anymore
            // otherwise all planet invites will be uncached on planet shutdown
            if (!planetManager.has(planetId)) {
                invitesManager.unLoadInvitesForSender(playerId);
                invitesManager.unLoadInvitesForRecipient(playerId);
            }
        }));
    }
}
