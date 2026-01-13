package gg.mylittleplanet.skyblock.server.proxy.backend_bound.listener;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.proxy.backend_bound.ProxyBackendBoundEventSubscriber;
import gg.mylittleplanet.skyblock.server.proxy.backend_bound.event.ProxyServerPingEvent;
import gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.server.UpstreamServerPingResponseEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ProxyServerPingEvent.class)
public class ProxyServerPingListener implements ProxyBackendBoundEventSubscriber<ProxyServerPingEvent> {

    @Override
    public void onEventInternal(@NotNull ProxyServerPingEvent event) {
        INSTANCE.getProxyEventBus().post(new UpstreamServerPingResponseEvent());
    }
}
