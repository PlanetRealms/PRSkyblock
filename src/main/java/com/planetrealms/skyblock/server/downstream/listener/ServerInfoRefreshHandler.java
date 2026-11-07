package com.planetrealms.skyblock.server.downstream.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.server.ServerInfoRefreshNotification;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** Refresh proxy state after its restart, including auction and booster snapshots. */
@PRNotificationListener(ServerInfoRefreshNotification.class)
public final class ServerInfoRefreshHandler implements NotificationHandler<ServerInfoRefreshNotification> {
    @Override
    public void handle(ServerInfoRefreshNotification notification) {
        INSTANCE.getServerStartupManager().informServerStartup();
    }
}
