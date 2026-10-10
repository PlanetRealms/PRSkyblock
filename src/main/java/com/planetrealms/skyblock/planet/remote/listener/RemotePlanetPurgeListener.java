package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetPurgeEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetPurgeEvent.class)
public class RemotePlanetPurgeListener implements PlanetEventSubscriber<RemotePlanetPurgeEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPurgeEvent event) {
        final var planetId = event.getPlanetId();
        this.remotePlanetManager.removeAllByPlanetId(planetId);
        this.planetDataManager.removeFromCache(planetId);
        this.planetDataManager.setCachedPlanetTag(planetId, null);
    }
}
