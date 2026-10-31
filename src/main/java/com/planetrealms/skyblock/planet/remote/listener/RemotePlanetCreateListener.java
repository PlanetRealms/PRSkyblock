package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetCreateEvent.class)
public class RemotePlanetCreateListener implements PlanetEventSubscriber<RemotePlanetCreateEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();


    @Override
    public void onEventInternal(@NotNull RemotePlanetCreateEvent event) {
        final RemotePlanetData data = event.getPlanetData();

        this.remotePlanetManager.add(event.getOriginServerId(), data);

    }
}