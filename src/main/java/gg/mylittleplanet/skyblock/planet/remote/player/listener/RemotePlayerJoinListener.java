package gg.mylittleplanet.skyblock.planet.remote.player.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.player.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
@MLPRemoteListener(eventType = RemotePlayerJoinEvent.class)
public class RemotePlayerJoinListener implements  EventSubscriber<RemotePlayerJoinEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerJoinEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final UUID playerId = mlpPlayer.getPlayerId();
        final String playerName = mlpPlayer.getPlayerName();

        playerManager.setPlayerName(mlpPlayer, playerName);
        playerManager.addOnlinePlayer(event.getInstanceId(), playerId, playerName);
    }
}
