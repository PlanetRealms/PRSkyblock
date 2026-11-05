package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.communication.BackendPlanetLoadRequest;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(BackendPlanetLoadRequest.class)
public class BackendPlanetLoadRequestHandler implements RequestHandler<BackendPlanetLoadRequest, RemotePlanetData> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RemotePlanetData> handle(@NotNull BackendPlanetLoadRequest event) {
        return this.planetManager.resolveLocalPlanetInstanceAsync(null, event.getPlanetId())
                .<RemotePlanetData>thenCompose(planet ->
                        CompletableFuture.completedFuture(
                                // planet can be null if it was not created yet
                                        planet == null ? null : RemotePlanetData.of(planet)
                        )
                )
                .exceptionally(throwable -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Error while loading forwarded planet instance",
                            throwable
                    );
                    return null;
                });
    }
}
