package gg.mylittleplanet.skyblock.server.downstream.listener;

import gg.mylittleplanet.protocol.event.server.DownstreamServerInfoRequestEvent;
import gg.mylittleplanet.protocol.event.server.UpstreamServerStartupEvent;
import gg.mylittleplanet.protocol.server.ProtocolServerData;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.event.DownstreamEventSubscriber;

import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamServerInfoRequestEvent.class)
public class DownstreamServerInfoRequestListener implements DownstreamEventSubscriber<DownstreamServerInfoRequestEvent> {

    @Override
    public void onEventInternal(@NotNull DownstreamServerInfoRequestEvent event) {
        // we resend the event since the proxy just requested it
        INSTANCE.getProxyEventBus().post(new UpstreamServerStartupEvent(ProtocolServerData.build()));
    }
}
