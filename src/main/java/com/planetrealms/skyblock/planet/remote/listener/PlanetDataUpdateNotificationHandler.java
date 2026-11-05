package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.PlanetDataUpdateNotification;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlanetDataUpdateNotification.class)
public class PlanetDataUpdateNotificationHandler implements NotificationHandler<PlanetDataUpdateNotification> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void handle(@NotNull PlanetDataUpdateNotification event) {
        final String instanceId = event.getOriginInstanceId();
        final UUID planetId = event.getPlanetId();

        final RemotePlanetData data = event.getPlanetData();
        // update the remote planet data with the new changes
        remotePlanetManager.add(instanceId, event.getPlanetData());
        // this is done so if this server uses the planet data but the planet is not loaded here it will force
        // it to re-fetch the data from the database where it's now saved with the new changes
        planetDataManager.removeFromCache(planetId);
    }
}