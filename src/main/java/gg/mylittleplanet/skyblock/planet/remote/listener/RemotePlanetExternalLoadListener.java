package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetExternalLoadEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetExternalLoadEvent.class)
public class RemotePlanetExternalLoadListener implements EventSubscriber<RemotePlanetExternalLoadEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetExternalLoadEvent event) {
        this.planetManager.resolveLocalPlanetInstanceAsync(null, event.getPlanetId())
                .thenAccept(ignored -> {});
    }
}