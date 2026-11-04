package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.event.tag.ForwardPlanetSetPlanetTagEvent;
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

        return INSTANCE.getCommunicator()
                .forward(
                        server,
                        new ForwardPlanetSetPlanetTagEvent(planetId, tag)
                )
                .thenApply(success -> {
                    if (Boolean.TRUE.equals(success))
                        planetDataManager.setCachedPlanetTag(planetId, tag);
                    return success;
                });
    }
}
