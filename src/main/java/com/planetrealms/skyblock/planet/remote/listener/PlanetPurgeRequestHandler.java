package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.PlanetPurgeRequest;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlanetPurgeRequest.class)
public class PlanetPurgeRequestHandler implements RequestHandler<PlanetPurgeRequest, Boolean> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull PlanetPurgeRequest event) {
        return this.planetManager.purgePlanetAsync(event.getPlanetId())
                .thenApply(success -> success);
    }
}
