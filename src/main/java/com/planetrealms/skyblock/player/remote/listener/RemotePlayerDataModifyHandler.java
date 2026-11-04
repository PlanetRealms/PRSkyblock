package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerDataModifyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemotePlayerDataModifyEvent.class)
public class RemotePlayerDataModifyHandler implements NotificationHandler<RemotePlayerDataModifyEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void handle(@NotNull RemotePlayerDataModifyEvent event) {
        final UUID playerId = event.getPlayerId();

        final RemotePlayerData data = event.getData();

        this.playerManager.addOnlinePlayer(event.getOriginInstanceId(), data);
        this.playerManager.setPlayerPlanetId(playerId, data.getPlanetId());
    }
}
