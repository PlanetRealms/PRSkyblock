package com.planetrealms.skyblock.booster.downstream.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.booster.GlobalBoosterUpsertNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(GlobalBoosterUpsertNotification.class)
public class GlobalBoosterUpsertHandler implements NotificationHandler<GlobalBoosterUpsertNotification> {
    @Override
    public void handle(@NotNull GlobalBoosterUpsertNotification event) {
        INSTANCE.getBoosterManager().upsertGlobalBooster(event.getBooster());
    }
}
