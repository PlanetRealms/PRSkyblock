package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.server.remote.ForwardRequestMonitor;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.communication.tag.PlanetSetPlanetTagRequest;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public final class PlanetTagForwarder {
    private PlanetTagForwarder() {
    }

    public static @NotNull CompletableFuture<Boolean> setTag(
            @NotNull UUID planetId,
            @Nullable String tag,
            @NotNull String server
    ) {
        final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

        if (server.equals(INSTANCE.getServerId())) {
            final PlanetData planetData = planetDataManager.getFromCache(planetId);
            if (planetData == null)
                return CompletableFuture.completedFuture(false);

            planetDataManager.setPlanetTag(planetData, tag);
            return CompletableFuture.completedFuture(true);
        }

        return ForwardRequestMonitor.forward(
                        server,
                        new PlanetSetPlanetTagRequest(planetId, tag),
                        DebugSourceImpl.PLANET_TAG,
                        "set planet tag for " + planetId
                )
                .thenApply(success -> {
                    if (Boolean.TRUE.equals(success))
                        planetDataManager.setCachedPlanetTag(planetId, tag);
                    return success;
                });
    }
}
