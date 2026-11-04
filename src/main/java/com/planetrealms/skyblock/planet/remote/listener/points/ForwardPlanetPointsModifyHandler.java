package com.planetrealms.skyblock.planet.remote.listener.points;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.event.points.ForwardPlanetPointsModifyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetPointsModifyEvent.class)
public class ForwardPlanetPointsModifyHandler implements RequestHandler<ForwardPlanetPointsModifyEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlanetPointsModifyEvent request) {
        try {
            return CompletableFuture.completedFuture(this.execute(request));
        } catch (Exception error) {
            return CompletableFuture.failedFuture(error);
        }
    }

    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    private boolean execute(@NotNull ForwardPlanetPointsModifyEvent event) {
        final UUID planetId = event.getPlanetId();
        final PlanetData planetData = this.planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not modify points for planet " + planetId + " because planet data is null in cache"
            );
            return false;
        }

        planetData.addPoints(event.getSourceType(), event.getContext());
        return true;
    }
}
