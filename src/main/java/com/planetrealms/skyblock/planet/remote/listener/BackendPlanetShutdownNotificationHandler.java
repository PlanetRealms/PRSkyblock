package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.BackendPlanetShutdownNotification;
import org.jetbrains.annotations.NotNull;

@PRNotificationListener(BackendPlanetShutdownNotification.class)
public class BackendPlanetShutdownNotificationHandler implements NotificationHandler<BackendPlanetShutdownNotification> {
    private final RemotePlanetManager remotePlanetManager = PRSkyblock.INSTANCE.getRemotePlanetManager();

    @Override
    public void handle(@NotNull BackendPlanetShutdownNotification event) {
        final String instanceId = event.getOriginInstanceId();

        // update our local cache of remote planets
        remotePlanetManager.removeByPlanetId(instanceId, event.getPlanetData().getPlanetId());
    }
}