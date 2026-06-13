package com.planetrealms.skyblock.server.downstream.listener;

import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.server.DownstreamServerInfoRequestEvent;
import com.planetrealms.protocol.annotation.PRRemoteListener;

import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamServerInfoRequestEvent.class)
public class DownstreamServerInfoRequestListener implements ProtocolEventSubscriber<DownstreamServerInfoRequestEvent> {

    @Override
    public void onEventInternal(@NotNull DownstreamServerInfoRequestEvent event) {
        // we resend the event since the proxy just requested it
        INSTANCE.getServerStartupManager().informServerStartup(0);
    }
}
