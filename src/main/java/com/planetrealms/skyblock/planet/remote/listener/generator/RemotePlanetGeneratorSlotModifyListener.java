package com.planetrealms.skyblock.planet.remote.listener.generator;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.generator.RemotePlanetGeneratorSlotModifyEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetGeneratorSlotModifyEvent.class)
public class RemotePlanetGeneratorSlotModifyListener implements PlanetEventSubscriber<RemotePlanetGeneratorSlotModifyEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetGeneratorSlotModifyEvent event) {
        final PlanetData planetData = planetDataManager.getFromCache(event.getPlanetId());
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not modify generator slots for planet " + event.getPlanetId() + " because planet data is null in cache"
            );
            return;
        }

        planetData.modifySlots(event.getOperation(), event.getSlots());
    }
}
