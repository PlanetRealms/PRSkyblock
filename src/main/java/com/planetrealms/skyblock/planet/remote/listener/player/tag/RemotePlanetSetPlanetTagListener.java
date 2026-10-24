package com.planetrealms.skyblock.planet.remote.listener.player.tag;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.tag.RemotePlanetSetPlanetTagEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetSetPlanetTagEvent.class)
public class RemotePlanetSetPlanetTagListener implements PlanetEventSubscriber<RemotePlanetSetPlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetSetPlanetTagEvent event) {
        this.planetDataManager.setCachedPlanetTag(event.getPlanetId(), event.getTag());
    }
}
