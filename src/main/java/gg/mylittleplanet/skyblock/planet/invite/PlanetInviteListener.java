package gg.mylittleplanet.skyblock.planet.invite;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.event.PlanetShutdownEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetInviteListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetInvitesManager invitesManager = INSTANCE.getPlanetInvitesManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onPlayerJoin(MLPPlayerJoinEvent event) {
        System.out.println("MLP PLAYER JOIN EVENT");
        invitesManager.loadInvitesForRecipient(event.getPlayer().getPlayerId());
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
            final UUID planetId = playerManager.getPlanetIdForPlayer(player.getUniqueId());
            // this is done in case the player has some invites loaded here but the planet is not loaded anymore
            // otherwise all planet invites will be uncached on planet shutdown
            if (!planetManager.has(planetId)) {
                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLANET_DATA,
                        String.format(
                                "Unloading invites for player %s (%s) on quit (planet not loaded)",
                                player.getName(),
                                playerId
                        )
                );
                invitesManager.unLoadInvitesForSender(playerId);
                invitesManager.unLoadInvitesForRecipient(playerId);
            }
        }));
    }
}
