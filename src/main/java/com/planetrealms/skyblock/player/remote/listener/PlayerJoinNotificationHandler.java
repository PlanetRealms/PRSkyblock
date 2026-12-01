package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.communication.PlayerJoinNotification;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerJoinNotification.class)
public class PlayerJoinNotificationHandler implements NotificationHandler<PlayerJoinNotification> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void handle(@NotNull PlayerJoinNotification event) {
        final UUID playerId = event.getPlayerId();
        final RemotePlayerData playerData = event.getRemotePlayerData();
        final String playerName = playerData.getPlayerName();

        this.playerManager.updateCachedDatabasePlayerName(playerId, playerName, event.getOldPlayerName());
        this.playerManager.addOnlinePlayer(event.getOriginInstanceId(), playerData);
        this.playerManager.updateCachedPlayerPlanetId(playerId, playerData.getPlanetId());
        // remove from local cache if it exists
        // could be for example because we needed to load the data for the player here for some reason,
        // and he was offline but from now on we can use the remote player data
        this.playerManager.removeFromCache(playerId);
    }
}
