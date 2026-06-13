package com.planetrealms.skyblock.server.downstream.listener;

import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.server.DownstreamServerPingEvent;
import com.planetrealms.protocol.event.server.UpstreamServerPingResponseEvent;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamServerPingEvent.class)
public class DownstreamServerPingListener implements ProtocolEventSubscriber<DownstreamServerPingEvent> {

    @Override
    public void onEventInternal(@NotNull DownstreamServerPingEvent event) {
        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamServerPingResponseEvent());
    }
}
