package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.PlanetForwardCreateEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(PlanetForwardCreateEvent.class)
public class PlanetForwardCreateListener implements EventSubscriber<PlanetForwardCreateEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEvent(@NotNull PlanetForwardCreateEvent event) {
        final PlanetData newPlanetData = new PlanetData(event.getPlayerId(), event.getTemplate());
        this.planetManager.createNewPlanetInstanceAsync(newPlanetData)
                .thenAccept(ignored -> {});
    }
}