package com.planetrealms.skyblock.server.downstream.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.server.ServerPingNotification;
import com.planetrealms.protocol.communication.server.ServerPingResponseNotification;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(ServerPingNotification.class)
public final class ServerPingHandler implements NotificationHandler<ServerPingNotification> {
    @Override
    public void handle(ServerPingNotification notification) {
        INSTANCE.getCommunicator().notifyProxy(new ServerPingResponseNotification());
    }
}
