package com.planetrealms.skyblock.planet.remote.listener.player.points;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.points.gui.PlanetPointsGUI;
import com.planetrealms.skyblock.planet.remote.event.player.points.ForwardPlanetPlayerPurchasePointEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetPlayerPurchasePointEvent.class)
public class ForwardPlanetPlayerPurchasePointHandler implements RequestHandler<ForwardPlanetPlayerPurchasePointEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlanetPlayerPurchasePointEvent request) {
        try {
            this.execute(request);
            return CompletableFuture.completedFuture(true);
        } catch (Exception error) {
            return CompletableFuture.failedFuture(error);
        }
    }

    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    private void execute(@NotNull ForwardPlanetPlayerPurchasePointEvent event) {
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