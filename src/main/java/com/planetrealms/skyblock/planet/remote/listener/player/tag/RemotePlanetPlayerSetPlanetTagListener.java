package com.planetrealms.skyblock.planet.remote.listener.player.tag;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.tag.RemotePlanetSetPlanetTagEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetSetPlanetTagEvent.class)
public class RemotePlanetPlayerSetPlanetTagListener implements PlanetEventSubscriber<RemotePlanetSetPlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetSetPlanetTagEvent event) {
        final UUID planetId = event.getPlanetId();
        final String tag = event.getTag();

        if (!event.getTargetServer().equals(INSTANCE.getServerId())) {
            planetDataManager.setCachedPlanetTag(planetId, tag);
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not set planet tag for planet " + planetId + " because planet data is null in cache"
            );
            return;
        }

        planetDataManager.setPlanetTag(planetData, tag);
    }
}