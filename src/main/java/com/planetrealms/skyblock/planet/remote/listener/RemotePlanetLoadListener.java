package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetLoadEvent.class)
public class RemotePlanetLoadListener implements PlanetEventSubscriber<RemotePlanetLoadEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetLoadEvent event) {
        final RemotePlanetData planetData = event.getPlanetData();

        this.remotePlanetManager.add(event.getOriginServerId(), planetData);
    }
}