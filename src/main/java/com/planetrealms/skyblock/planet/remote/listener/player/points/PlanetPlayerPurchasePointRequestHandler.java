package com.planetrealms.skyblock.planet.remote.listener.player.points;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.points.gui.PlanetPointsGUI;
import com.planetrealms.skyblock.planet.remote.communication.player.points.PlanetPlayerPurchasePointRequest;
import com.planetrealms.toolkit.task.Tasks;

import java.util.concurrent.CompletableFuture;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlanetPlayerPurchasePointRequest.class)
public class PlanetPlayerPurchasePointRequestHandler
        implements RequestHandler<PlanetPlayerPurchasePointRequest, Boolean> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public CompletableFuture<Boolean> handle(PlanetPlayerPurchasePointRequest request) {
        final CompletableFuture<Boolean> result = new CompletableFuture<>();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            final UUID planetId = request.getPlanetId();
            try {
                final PlanetData planetData = this.planetDataManager.getFromCache(planetId);
                if (planetData == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Cannot purchase points for unloaded planet " + planetId
                    );
                    result.complete(false);
                    return;
                }

                final int requested = request.getPointsPurchased();
                final long remaining = planetData.getPlanetConfig().pointPurchaseConfig().maxPlanetPoints()
                        - planetData.getPurchasedPointsToday();
                if (requested <= 0 || requested > remaining) {
                    result.complete(false);
                    return;
                }

                PlanetPointsGUI.handlePurchasePoints(
                        planetData,
                        request.getPlayerId(),
                        request.getPointsPurchased()
                );
                result.complete(true);
            } catch (Exception error) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_INSTANCE,
                        "Failed to purchase points for planet " + planetId,
                        error
                );
                result.completeExceptionally(error);
            }
        }));
        return result;
    }
}
