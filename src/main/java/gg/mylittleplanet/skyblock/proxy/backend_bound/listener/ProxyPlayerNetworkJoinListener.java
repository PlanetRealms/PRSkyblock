package gg.mylittleplanet.skyblock.proxy.backend_bound.listener;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.proxy.backend_bound.ProxyBackendBoundEventSubscriber;
import gg.mylittleplanet.skyblock.proxy.backend_bound.event.ProxyPlayerNetworkJoinEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ProxyPlayerNetworkJoinEvent.class)
public class ProxyPlayerNetworkJoinListener implements ProxyBackendBoundEventSubscriber<ProxyPlayerNetworkJoinEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull ProxyPlayerNetworkJoinEvent event) {
        this.planetManager.addOnlineMemberToPlanet(event.getPlayerId());
    }
}
