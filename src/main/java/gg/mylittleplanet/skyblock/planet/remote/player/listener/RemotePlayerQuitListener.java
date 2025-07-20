package gg.mylittleplanet.skyblock.planet.remote.player.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.player.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.planet.remote.player.event.RemotePlayerQuitEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
@MLPRemoteListener(eventType = RemotePlayerJoinEvent.class)
public class RemotePlayerQuitListener implements  EventSubscriber<RemotePlayerQuitEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerQuitEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final UUID playerId = mlpPlayer.getPlayerId();

        playerManager.removeOnlinePlayer(event.getInstanceId(), playerId);
    }
}
