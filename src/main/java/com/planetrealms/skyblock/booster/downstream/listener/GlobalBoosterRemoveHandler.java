package com.planetrealms.skyblock.booster.downstream.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.booster.GlobalBoosterRemoveNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(GlobalBoosterRemoveNotification.class)
public class GlobalBoosterRemoveHandler implements NotificationHandler<GlobalBoosterRemoveNotification> {
    @Override
    public void handle(@NotNull GlobalBoosterRemoveNotification event) {
        INSTANCE.getBoosterManager().removeGlobalBoosterFromCache(event.getBoosterId());
    }
}
