package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.PlanetCreateNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlanetCreateNotification.class)
public class PlanetCreateNotificationHandler implements NotificationHandler<PlanetCreateNotification> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();


    @Override
    public void handle(@NotNull PlanetCreateNotification event) {
        final RemotePlanetData data = event.getPlanetData();

        this.remotePlanetManager.add(event.getOriginInstanceId(), data);

    }
}