package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.communication.PlayerDataModifyNotification;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerDataModifyNotification.class)
public class PlayerDataModifyNotificationHandler implements NotificationHandler<PlayerDataModifyNotification> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void handle(@NotNull PlayerDataModifyNotification event) {
        final UUID playerId = event.getPlayerId();

        final RemotePlayerData data = event.getData();

        this.playerManager.addOnlinePlayer(event.getOriginInstanceId(), data);
        this.playerManager.updateCachedPlayerPlanetId(playerId, data.getPlanetId());
    }
}
