package gg.mylittleplanet.skyblock.server.downstream.listener;

import gg.mylittleplanet.protocol.event.ProtocolEventSubscriber;
import gg.mylittleplanet.protocol.event.server.DownstreamServerPingEvent;
import gg.mylittleplanet.protocol.event.server.UpstreamServerPingResponseEvent;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamServerPingEvent.class)
public class DownstreamServerPingListener implements ProtocolEventSubscriber<DownstreamServerPingEvent> {

    @Override
    public void onEventInternal(@NotNull DownstreamServerPingEvent event) {
        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamServerPingResponseEvent());
    }
}
