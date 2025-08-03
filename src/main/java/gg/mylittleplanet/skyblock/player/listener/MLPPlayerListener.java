package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerNetworkJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerNetworkQuitEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerQuitEvent;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.player.remote.listener.RemotePlayerNetworkQuitListener.notifyPlanetMembers;

/**
 * Handles player login and logout events to manage player data.
 * This listener preloads player data on login and saves it on logout.
 */
@MLPListener
@MLPRemoteListener(eventType = RemotePlayerJoinEvent.class)
public class MLPPlayerListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlayerLogin(AsyncPlayerPreLoginEvent event) {
        final UUID playerId = event.getUniqueId();
        // this will also preload the player data
        MLPPlayer mlpPlayer = playerManager.get(playerId);

        // if the player is not in the database, create a new MLPPlayer instance
        if (mlpPlayer == null) {
            mlpPlayer = new MLPPlayer(playerId);
            playerManager.add(playerId, mlpPlayer);
        }

        final String playerName = event.getName();
        final String oldPlayerName = mlpPlayer.getPlayerName();

        playerManager.setPlayerName(mlpPlayer, playerName);

        // check if player joined the network now or if he just switched servers
        if (playerManager.getOnlinePlayers(true).values().stream()
                .noneMatch(biMap -> biMap.containsKey(playerId))
        ) {
            // notify local members
            notifyPlanetMembers(playerId, playerName, mlpPlayer.getMemberPlanets());
            // notify remote members
            remoteEventBus.post(new RemotePlayerNetworkJoinEvent(playerId, playerName, mlpPlayer.getMemberPlanets()));
        }

        remoteEventBus.post(new RemotePlayerJoinEvent(playerId, playerName, oldPlayerName));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();

        taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final MLPPlayer mlpPlayer = playerManager.get(player.getUniqueId());

            playerManager.removeFromCache(player.getUniqueId());
            remoteEventBus.post(new RemotePlayerQuitEvent(mlpPlayer.getPlayerId()));

            // check if player left the network. For that we need to have a delayed task and check later if
            // he's still online anywhere
            // FIXME does this actually work? Test it out
            taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 40, ctx2 -> {
                if (playerManager.getOnlinePlayers(true).values().stream()
                        .noneMatch(biMap -> biMap.containsKey(player.getUniqueId()))) {

                    mlpPlayer.setLastSeenTimestamp(System.currentTimeMillis());

                    // notify local members
                    notifyPlanetMembers(player.getUniqueId(), player.getName(), mlpPlayer.getMemberPlanets());
                    // notify remote members
                    remoteEventBus.post(new RemotePlayerNetworkQuitEvent(player.getUniqueId(), player.getName(), mlpPlayer.getMemberPlanets()));
                }

                playerManager.saveValue(mlpPlayer);
            }));
        }));
    }
}
