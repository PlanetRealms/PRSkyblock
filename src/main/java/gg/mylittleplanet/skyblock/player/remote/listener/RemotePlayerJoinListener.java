package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerJoinEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerJoinEvent.class)
public class RemotePlayerJoinListener implements SkyblockRemoteEventSubscriber<RemotePlayerJoinEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerJoinEvent event) {
        final UUID playerId = event.getPlayerId();
        final String playerName = event.getPlayerName();
        final RemotePlayerData playerData = event.getRemotePlayerData();

        this.playerManager.updateCachedDatabasePlayerName(playerId, playerName, event.getOldPlayerName());
        this.playerManager.addOnlinePlayer(event.getOriginServerId(), playerData);
        // remove from local cache if it exists
        // could be for example because we needed to load the data for the player here for some reason,
        // and he was offline but from now on we can use the remote player data
        this.playerManager.removeFromCache(playerId);
    }
}
