package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlayerJoinEvent.class)
public class RemotePlayerJoinListener implements EventSubscriber<RemotePlayerJoinEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemotePlayerJoinEvent event) {
        final UUID playerId = event.getPlayerId();
        final String playerName = event.getPlayerName();

        playerManager.updateCachedDatabasePlayerName(playerId, event.getPlayerName(), event.getOldPlayerName());
        playerManager.addOnlinePlayer(event.getInstanceId(), playerId, playerName);
        // remove from local cache if it exists
        // could be for example because we needed to load the data for the player here for some reason,
        // and he was offline but from now on we can use the remote player data
        playerManager.removeFromCache(playerId);
    }
}
