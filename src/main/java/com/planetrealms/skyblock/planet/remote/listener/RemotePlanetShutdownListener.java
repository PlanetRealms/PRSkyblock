package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetShutdownEvent;
import org.jetbrains.annotations.NotNull;

@PRRemoteListener(RemotePlanetShutdownEvent.class)
public class RemotePlanetShutdownListener implements PlanetEventSubscriber<RemotePlanetShutdownEvent> {
    private final RemotePlanetManager remotePlanetManager = PRSkyblock.INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetShutdownEvent event) {
        final String instanceId = event.getOriginServerId();

        // update our local cache of remote planets
        remotePlanetManager.removeByPlanetId(instanceId, event.getPlanetData().getPlanetId());
    }
}