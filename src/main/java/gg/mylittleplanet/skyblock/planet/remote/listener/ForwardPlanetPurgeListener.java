package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetPurgeEvent;
import org.jspecify.annotations.NonNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ForwardPlanetPurgeListener implements PlanetEventSubscriber<ForwardPlanetPurgeEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NonNull ForwardPlanetPurgeEvent event) {
        this.planetManager.purgePlanet(event.getPlanetId());
    }
}
