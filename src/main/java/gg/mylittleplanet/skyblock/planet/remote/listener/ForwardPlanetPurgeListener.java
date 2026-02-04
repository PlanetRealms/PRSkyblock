package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetPurgeEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(ForwardPlanetPurgeEvent.class)
public class ForwardPlanetPurgeListener implements PlanetEventSubscriber<ForwardPlanetPurgeEvent> {
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull ForwardPlanetPurgeEvent event) {
        planetManager.purgePlanet(event.getPlanetId());
    }
}