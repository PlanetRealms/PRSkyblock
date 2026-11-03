package com.planetrealms.skyblock.booster.downstream.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.booster.DownstreamGlobalBoosterUpsertEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamGlobalBoosterUpsertEvent.class)
public class DownstreamGlobalBoosterUpsertListener implements ProtocolEventSubscriber<DownstreamGlobalBoosterUpsertEvent> {
    @Override
    public void onEventInternal(@NotNull DownstreamGlobalBoosterUpsertEvent event) {
        INSTANCE.getBoosterManager().upsertGlobalBooster(event.getBooster());
    }
}
