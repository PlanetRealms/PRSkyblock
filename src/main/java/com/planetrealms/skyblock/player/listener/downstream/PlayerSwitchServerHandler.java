package com.planetrealms.skyblock.player.listener.downstream;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.player.connection.PlayerSwitchServerNotification;
import com.planetrealms.skyblock.player.PRPlayerManager;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerSwitchServerNotification.class)
public final class PlayerSwitchServerHandler implements NotificationHandler<PlayerSwitchServerNotification> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void handle(PlayerSwitchServerNotification notification) {
        this.playerManager.removeOnlinePlayer(notification.getPreviousServer(), notification.getPlayerId());
    }
}
