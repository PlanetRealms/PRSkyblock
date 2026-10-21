package com.planetrealms.skyblock.planet.remote.listener.player.points;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.points.gui.PlanetPointsGUI;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.points.RemotePlanetPlayerPurchasePointEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetPlayerPurchasePointEvent.class)
public class RemotePlanetPlayerPurchasePointListener implements PlanetEventSubscriber<RemotePlanetPlayerPurchasePointEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerPurchasePointEvent event) {
        final UUID planetId = event.getPlanetId();

        final PlanetData planetData = this.planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not purchase points for planet " + planetId + " because planet data is null in cache"
            );
            return;
        }

        try {
            PlanetPointsGUI.handlePurchasePoints(planetData, event.getPlayerId(), event.getPointsPurchased());
        } catch (Exception e) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Failed to process purchase points event for planet " + planetId,
                    e
            );
        }
    }
}