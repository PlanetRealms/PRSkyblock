package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetCreateRequestEvent;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetLoadRequestEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Handles remote planet operations such as creation.
 * Uses RPCs for communicating with another backend server.
 */
public class ForwardPlanetManager {

    public @NotNull CompletableFuture<@Nullable RemotePlanetData> forwardPlanetCreate(@NotNull UUID playerId, @NotNull String server, @NotNull String template) {
        final RemotePlanetCreateRequestEvent event = new RemotePlanetCreateRequestEvent(playerId, template);

        return INSTANCE.getRemoteEventBus()
                .postToServerAndWaitForResponse(event, server)
                .thenCompose(response -> CompletableFuture.completedFuture(response.getPlanetData()))
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_ACTION,
                            "Unable to forward planet creation",
                            ex
                    );
                    return null;
                });
    }

    public @NotNull CompletableFuture<@Nullable RemotePlanetData> forwardPlanetLoad(@NotNull UUID planetId, @NotNull String server) {
        final RemotePlanetLoadRequestEvent event = new RemotePlanetLoadRequestEvent(planetId);

        return INSTANCE.getRemoteEventBus()
                .postToServerAndWaitForResponse(event, server)
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_ACTION,
                            "Unable to forward planet loading",
                            ex
                    );
                    return null;
                });
    }
}
