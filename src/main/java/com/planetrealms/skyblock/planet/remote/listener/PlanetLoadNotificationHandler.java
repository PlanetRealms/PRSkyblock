package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.PlanetLoadNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlanetLoadNotification.class)
public class PlanetLoadNotificationHandler implements NotificationHandler<PlanetLoadNotification> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void handle(@NotNull PlanetLoadNotification event) {
        final RemotePlanetData planetData = event.getPlanetData();

        this.remotePlanetManager.add(event.getOriginInstanceId(), planetData);
    }
}