package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetPurgeEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemotePlanetPurgeEvent.class)
public class RemotePlanetPurgeHandler implements NotificationHandler<RemotePlanetPurgeEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void handle(@NotNull RemotePlanetPurgeEvent event) {
        final var planetId = event.getPlanetId();
        this.planetDataManager.removeFromCache(planetId);
        this.planetDataManager.setCachedPlanetTag(planetId, null);

    }
}
