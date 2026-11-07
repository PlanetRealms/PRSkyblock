package com.planetrealms.skyblock.planet.remote.listener.player.region;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.region.PlanetRegionUnlockService;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.communication.player.region.PlanetRegionUnlockRequest;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** Adapts forwarded unlock requests to the authoritative domain service. */
@PRRequestListener(PlanetRegionUnlockRequest.class)
@NotNullByDefault
public final class PlanetRegionUnlockRequestHandler
        implements RequestHandler<PlanetRegionUnlockRequest, RemotePlanetData> {
    private final PlanetRegionUnlockService regionUnlockService = INSTANCE.getPlanetRegionUnlockService();

    @Override
    public CompletableFuture<@Nullable RemotePlanetData> handle(PlanetRegionUnlockRequest event) {
        return regionUnlockService.unlock(
                event.getPlayerId(),
                event.getPlanetId(),
                event.getRegionId()
        ).exceptionally(error -> {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_UPGRADES,
                    "Failed to handle forwarded region unlock " + event.getRegionId()
                            + " for planet " + event.getPlanetId(),
                    error
            );
            return null;
        });
    }
}
