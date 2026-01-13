package gg.mylittleplanet.skyblock.server.proxy.backend_bound.listener;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.proxy.backend_bound.ProxyBackendBoundEventSubscriber;
import gg.mylittleplanet.skyblock.server.proxy.backend_bound.event.ProxyRequestServerInfoEvent;
import gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.server.UpstreamServerStartupEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ProxyRequestServerInfoEvent.class)
public class ProxyRequestServerInfoListener implements ProxyBackendBoundEventSubscriber<ProxyRequestServerInfoEvent> {

    @Override
    public void onEventInternal(@NotNull ProxyRequestServerInfoEvent event) {
        // we resend the event since the proxy just requested it
        INSTANCE.getProxyEventBus().post(new UpstreamServerStartupEvent(RemoteServerData.build()));
    }
}
