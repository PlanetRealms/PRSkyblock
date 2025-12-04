package gg.mylittleplanet.skyblock.proxy.backend_bound.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.proxy.ServerTypeManager;
import gg.mylittleplanet.skyblock.proxy.backend_bound.event.ProxyPlayerRedirectResponseEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(ProxyPlayerRedirectResponseEvent.class)
public class ProxyPlayerRedirectResponseListener implements EventSubscriber<ProxyPlayerRedirectResponseEvent> {
    private final ServerTypeManager serverTypeManager = MLPSkyblock.INSTANCE.getServerTypeManager();

    @Override
    public void onEvent(@NotNull ProxyPlayerRedirectResponseEvent event) {
        this.serverTypeManager.onResponse(event.getPlayerId(), event.getTargetServer());
    }
}
