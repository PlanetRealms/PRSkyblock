package com.planetrealms.skyblock.booster.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.skyblock.booster.remote.event.RemoteGlobalBoosterRemoveEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemoteGlobalBoosterRemoveEvent.class)
public class RemoteGlobalBoosterRemoveListener implements SkyblockRemoteEventSubscriber<RemoteGlobalBoosterRemoveEvent> {
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();

    @Override
    public void onEventInternal(@NotNull RemoteGlobalBoosterRemoveEvent event) {
        this.boosterManager.removeFromCache(event.getBoosterId());
    }
}
