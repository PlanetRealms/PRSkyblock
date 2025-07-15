package gg.mylittleplanet.skyblock.player;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.event.RemotePlayerQuitEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Handles player login and logout events to manage player data.
 * This listener preloads player data on login and saves it on logout.
 */
@MLPListener
@MLPRemoteListener(eventTypes = {RemotePlayerJoinEvent.class})
public class MLPPlayerListener implements Listener, EventSubscriber<RemotePlayerJoinEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlayerLogin(AsyncPlayerPreLoginEvent event) {
        final UUID playerId = event.getUniqueId();
        // this will also preload the player data
        final MLPPlayer mlpPlayer = playerManager.get(playerId);
        playerManager.setPlayerName(playerId, event.getName());
        remoteEventBus.post(new RemotePlayerJoinEvent(mlpPlayer));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerQuit(PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.get(player.getUniqueId());

        playerManager.savePlayer(mlpPlayer);
        playerManager.removeFromCache(player.getUniqueId());
        remoteEventBus.post(new RemotePlayerQuitEvent(mlpPlayer));
    }

    @Override
    public void onEvent(@NotNull RemotePlayerJoinEvent remotePlayerJoinEvent) {
        final MLPPlayer mlpPlayer = remotePlayerJoinEvent.getPlayer();

        playerManager.setPlayerName(mlpPlayer.getPlayerId(), mlpPlayer.getPlayerName());
        System.out.println("SET REMOTE PLAYER NAME: " + mlpPlayer.getPlayerName() + " (" + mlpPlayer.getPlayerId() + ")");
    }
}
