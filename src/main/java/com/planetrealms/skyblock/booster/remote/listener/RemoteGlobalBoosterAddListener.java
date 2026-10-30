package com.planetrealms.skyblock.booster.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.skyblock.booster.remote.event.RemoteGlobalBoosterAddEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemoteGlobalBoosterAddEvent.class)
public class RemoteGlobalBoosterAddListener implements SkyblockRemoteEventSubscriber<RemoteGlobalBoosterAddEvent> {
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();

    @Override
    public void onEventInternal(@NotNull RemoteGlobalBoosterAddEvent event) {
        this.boosterManager.cacheGlobalBoosterFromRemote(event.getBooster());
    }
}
