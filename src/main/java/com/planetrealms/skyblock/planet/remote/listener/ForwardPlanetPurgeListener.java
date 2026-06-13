package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetPurgeEvent;
import org.jspecify.annotations.NonNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class ForwardPlanetPurgeListener implements PlanetEventSubscriber<ForwardPlanetPurgeEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NonNull ForwardPlanetPurgeEvent event) {
        this.planetManager.purgePlanet(event.getPlanetId());
    }
}
