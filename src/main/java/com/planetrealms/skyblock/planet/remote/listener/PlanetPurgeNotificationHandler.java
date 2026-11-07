package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.communication.PlanetPurgeNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlanetPurgeNotification.class)
public class PlanetPurgeNotificationHandler implements NotificationHandler<PlanetPurgeNotification> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void handle(@NotNull PlanetPurgeNotification event) {
        final var planetId = event.getPlanetId();
        this.planetDataManager.removeFromCache(planetId);
        this.planetDataManager.setCachedPlanetTag(planetId, null);

    }
}
