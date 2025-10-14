package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.ForwardPlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetLoadEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ForwardPlanetLoadEvent.class)
public class ForwardPlanetLoadListener implements EventSubscriber<ForwardPlanetLoadEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final ForwardPlanetManager forwardPlanetManager = INSTANCE.getForwardPlanetManager();

    @Override
    public void onEvent(@NotNull ForwardPlanetLoadEvent event) {
        this.planetManager.resolveLocalPlanetInstanceAsync(null, event.getPlanetId())
                .thenAccept(planetInstance -> {
                    if (planetInstance != null) return;

                    this.forwardPlanetManager.onRemotePlanetLoad(event.getPlanetId(), null);
                });
    }
}