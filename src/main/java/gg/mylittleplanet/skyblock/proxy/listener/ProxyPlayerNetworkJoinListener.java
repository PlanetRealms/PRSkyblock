package gg.mylittleplanet.skyblock.proxy.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.proxy.event.ProxyPlayerNetworkJoinEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ProxyPlayerNetworkJoinEvent.class)
public class ProxyPlayerNetworkJoinListener implements EventSubscriber<ProxyPlayerNetworkJoinEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEvent(@NotNull ProxyPlayerNetworkJoinEvent event) {
        this.planetManager.addOnlineMemberToPlanet(event.getPlayerId());
    }
}
