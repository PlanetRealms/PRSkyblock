package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetForwardCreateEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetForwardCreateEvent.class)
public class RemotePlanetForwardCreateListener implements EventSubscriber<RemotePlanetForwardCreateEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetForwardCreateEvent event) {
        final PlanetData newPlanetData = new PlanetData(event.getPlayerId(), event.getTemplate());
        this.planetManager.createNewPlanetInstanceAsync(newPlanetData)
                .thenAccept(ignored -> {});
    }
}