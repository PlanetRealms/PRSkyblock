package com.planetrealms.skyblock.planet.listener.downstream;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.communication.planet.PlanetLoadRequest;
import com.planetrealms.protocol.communication.planet.PlanetLoadResult;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlanetLoadRequest.class)
public final class PlanetLoadRequestHandler implements RequestHandler<PlanetLoadRequest, PlanetLoadResult> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public CompletableFuture<PlanetLoadResult> handle(PlanetLoadRequest request) {
        return this.planetManager.resolveLocalPlanetInstanceAsync(null, request.getPlanetId())
                .thenCompose(planet -> ForwardRequestExecution.onMainThread(() -> {
                    if (planet == null) {
                        return null;
                    }
                    if (request.getLoader() != null) {
                        planet.addOnlineMember(request.getLoader());
                    }
                    return new PlanetLoadResult(
                            planet.getPlanetId(),
                            RemotePlanetData.of(planet).toProtocolData()
                    );
                }))
                .exceptionally(error -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Unable to load planet " + request.getPlanetId() + " for proxy",
                            error
                    );
                    return null;
                });
    }
}
