package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetPurgeEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(ForwardPlanetPurgeEvent.class)
public class ForwardPlanetPurgeListener implements EventSubscriber<ForwardPlanetPurgeEvent> {
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();

    @Override
    public void onEvent(@NotNull ForwardPlanetPurgeEvent event) {
        planetManager.purgePlanet(event.getPlanetId());
    }
}