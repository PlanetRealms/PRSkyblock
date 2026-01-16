package gg.mylittleplanet.skyblock.server.downstream.listener;

import gg.mylittleplanet.protocol.event.ProtocolEventSubscriber;
import gg.mylittleplanet.protocol.event.server.DownstreamServerInfoRequestEvent;
import gg.mylittleplanet.protocol.event.server.UpstreamServerStartupEvent;
import gg.mylittleplanet.protocol.server.ProtocolServerData;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;

import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamServerInfoRequestEvent.class)
public class DownstreamServerInfoRequestListener implements ProtocolEventSubscriber<DownstreamServerInfoRequestEvent> {

    @Override
    public void onEventInternal(@NotNull DownstreamServerInfoRequestEvent event) {
        System.out.println("SERVER INFO REQUEST RECEIVED FROM PROXY");
        // we resend the event since the proxy just requested it
        INSTANCE.getProxyEventBus().post(new UpstreamServerStartupEvent(ProtocolServerData.build()));
    }
}
