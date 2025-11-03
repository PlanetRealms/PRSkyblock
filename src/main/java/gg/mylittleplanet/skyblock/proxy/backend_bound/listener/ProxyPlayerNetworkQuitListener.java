package gg.mylittleplanet.skyblock.proxy.backend_bound.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.proxy.backend_bound.event.ProxyPlayerNetworkQuitEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ProxyPlayerNetworkQuitEvent.class)
public class ProxyPlayerNetworkQuitListener implements EventSubscriber<ProxyPlayerNetworkQuitEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEvent(@NotNull ProxyPlayerNetworkQuitEvent event) {
        this.planetManager.shutdownPlanetsForPlayer(event.getPlayerId());
    }
}
