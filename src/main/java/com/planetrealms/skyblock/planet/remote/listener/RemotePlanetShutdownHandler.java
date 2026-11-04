package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetShutdownEvent;
import org.jetbrains.annotations.NotNull;

@PRNotificationListener(RemotePlanetShutdownEvent.class)
public class RemotePlanetShutdownHandler implements NotificationHandler<RemotePlanetShutdownEvent> {
    private final RemotePlanetManager remotePlanetManager = PRSkyblock.INSTANCE.getRemotePlanetManager();

    @Override
    public void handle(@NotNull RemotePlanetShutdownEvent event) {
        final String instanceId = event.getOriginInstanceId();

        // update our local cache of remote planets
        remotePlanetManager.removeByPlanetId(instanceId, event.getPlanetData().getPlanetId());
    }
}