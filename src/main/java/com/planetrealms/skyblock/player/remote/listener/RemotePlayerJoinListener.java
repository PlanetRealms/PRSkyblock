package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerJoinEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerJoinEvent.class)
public class RemotePlayerJoinListener implements SkyblockRemoteEventSubscriber<RemotePlayerJoinEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerJoinEvent event) {
        final UUID playerId = event.getPlayerId();
        final RemotePlayerData playerData = event.getRemotePlayerData();
        final String playerName = playerData.getPlayerName();

        this.playerManager.updateCachedDatabasePlayerName(playerId, playerName, event.getOldPlayerName());
        this.playerManager.addOnlinePlayer(event.getOriginServerId(), playerData);
        // remove from local cache if it exists
        // could be for example because we needed to load the data for the player here for some reason,
        // and he was offline but from now on we can use the remote player data
        this.playerManager.removeFromCache(playerId);
    }
}
