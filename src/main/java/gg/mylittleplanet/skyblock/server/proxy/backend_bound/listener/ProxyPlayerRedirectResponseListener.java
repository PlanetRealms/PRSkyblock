package gg.mylittleplanet.skyblock.server.proxy.backend_bound.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.proxy.ServerTypeManager;
import gg.mylittleplanet.skyblock.server.proxy.backend_bound.ProxyBackendBoundEventSubscriber;
import gg.mylittleplanet.skyblock.server.proxy.backend_bound.event.ProxyPlayerRedirectResponseEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(ProxyPlayerRedirectResponseEvent.class)
public class ProxyPlayerRedirectResponseListener implements ProxyBackendBoundEventSubscriber<ProxyPlayerRedirectResponseEvent> {
    private final ServerTypeManager serverTypeManager = MLPSkyblock.INSTANCE.getServerTypeManager();

    @Override
    public void onEventInternal(@NotNull ProxyPlayerRedirectResponseEvent event) {
        this.serverTypeManager.onResponse(event.getPlayerId(), event.getTargetServer());
    }
}
