package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetCreateEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ForwardPlanetCreateEvent.class)
public class ForwardPlanetCreateListener implements EventSubscriber<ForwardPlanetCreateEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEvent(@NotNull ForwardPlanetCreateEvent event) {
        final PlanetData newPlanetData = new PlanetData(event.getPlayerId(), event.getTemplate());
        this.planetManager.createNewPlanetInstanceAsync(newPlanetData)
                .thenAccept(ignored -> {});
    }
}