package gg.mylittleplanet.skyblock.player.event;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerNetworkJoinEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static org.bukkit.event.EventPriority.MONITOR;

/**
 * Converts local player events to remote player events.
 * This is used to notify other servers about player actions such as login, logout, etc.
 */
@MLPListener
public class RemotePlanetEventConvertor implements Listener {
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlayerNetworkJoin(PlayerNetworkJoinEvent event) {
        final MLPPlayer player = event.getPlayer();
        remoteEventBus.post(new RemotePlayerNetworkJoinEvent(
                player.getPlayerId(),
                player.getPlayerName(),
                player.getMemberPlanet()
        ));
    }
}
