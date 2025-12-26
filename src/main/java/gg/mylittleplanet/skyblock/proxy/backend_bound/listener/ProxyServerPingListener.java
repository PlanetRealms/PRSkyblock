package gg.mylittleplanet.skyblock.proxy.backend_bound.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.proxy.backend_bound.event.ProxyServerPingEvent;
import gg.mylittleplanet.skyblock.proxy.proxy_bound.event.server.ProxyServerPingResponseEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ProxyServerPingEvent.class)
public class ProxyServerPingListener implements EventSubscriber<ProxyServerPingEvent> {

    @Override
    public void onEvent(@NotNull ProxyServerPingEvent event) {
        INSTANCE.getProxyEventBus().post(new ProxyServerPingResponseEvent());
    }
}
