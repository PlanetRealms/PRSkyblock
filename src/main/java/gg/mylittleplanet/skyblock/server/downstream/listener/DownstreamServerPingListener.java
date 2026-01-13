package gg.mylittleplanet.skyblock.server.downstream.listener;

import gg.mylittleplanet.protocol.event.server.DownstreamServerPingEvent;
import gg.mylittleplanet.protocol.event.server.UpstreamServerPingResponseEvent;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.event.DownstreamEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamServerPingEvent.class)
public class DownstreamServerPingListener implements DownstreamEventSubscriber<DownstreamServerPingEvent> {

    @Override
    public void onEventInternal(@NotNull DownstreamServerPingEvent event) {
        INSTANCE.getProxyEventBus().post(new UpstreamServerPingResponseEvent());
    }
}
