package gg.mylittleplanet.skyblock.proxy.backend_bound.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.proxy.backend_bound.event.ProxyRequestServerInfoEvent;
import gg.mylittleplanet.skyblock.proxy.proxy_bound.event.server.ProxyServerStartupEvent;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ProxyRequestServerInfoEvent.class)
public class ProxyRequestServerInfoListener implements EventSubscriber<ProxyRequestServerInfoEvent> {

    @Override
    public void onEvent(@NotNull ProxyRequestServerInfoEvent event) {
        // we resend the event since the proxy just requested it
        INSTANCE.getProxyEventBus().post(new ProxyServerStartupEvent(RemoteServerData.build()));
    }
}
