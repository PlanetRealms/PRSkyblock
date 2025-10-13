package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.ForwardRemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetForwardLoadEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetForwardLoadEvent.class)
public class RemotePlanetForwardLoadListener implements EventSubscriber<RemotePlanetForwardLoadEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final ForwardRemotePlanetManager forwardRemotePlanetManager = INSTANCE.getForwardRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetForwardLoadEvent event) {
        this.planetManager.resolveLocalPlanetInstanceAsync(null, event.getPlanetId())
                .thenAccept(planetInstance -> {
                    if (planetInstance != null) return;

                    this.forwardRemotePlanetManager.onRemotePlanetLoad(event.getPlanetId(), null);
                });
    }
}