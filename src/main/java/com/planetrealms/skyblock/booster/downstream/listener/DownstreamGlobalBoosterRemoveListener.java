package com.planetrealms.skyblock.booster.downstream.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.booster.DownstreamGlobalBoosterRemoveEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamGlobalBoosterRemoveEvent.class)
public class DownstreamGlobalBoosterRemoveListener implements ProtocolEventSubscriber<DownstreamGlobalBoosterRemoveEvent> {
    @Override
    public void onEventInternal(@NotNull DownstreamGlobalBoosterRemoveEvent event) {
        INSTANCE.getBoosterManager().removeGlobalBoosterFromCache(event.getBoosterId());
    }
}
