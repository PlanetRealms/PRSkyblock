package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.ForwardPlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.PlanetForwardLoadEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(PlanetForwardLoadEvent.class)
public class PlanetForwardLoadListener implements EventSubscriber<PlanetForwardLoadEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final ForwardPlanetManager forwardPlanetManager = INSTANCE.getForwardPlanetManager();

    @Override
    public void onEvent(@NotNull PlanetForwardLoadEvent event) {
        this.planetManager.resolveLocalPlanetInstanceAsync(null, event.getPlanetId())
                .thenAccept(planetInstance -> {
                    if (planetInstance != null) return;

                    this.forwardPlanetManager.onRemotePlanetLoad(event.getPlanetId(), null);
                });
    }
}