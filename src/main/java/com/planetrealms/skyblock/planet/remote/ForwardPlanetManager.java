package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.remote.communication.PlanetCreateRequest;
import com.planetrealms.skyblock.planet.remote.communication.BackendPlanetLoadRequest;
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
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();

    public @NotNull CompletableFuture<@Nullable RemotePlanetData> forwardPlanetCreate(@NotNull UUID playerId, @NotNull String server, @NotNull String template) {
        final PlanetCreateRequest event = new PlanetCreateRequest(playerId, template);

        return INSTANCE.getBackendRequestExecutor()
                .forward(server, event)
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
        final BackendPlanetLoadRequest event = new BackendPlanetLoadRequest(planetId);

        return INSTANCE.getBackendRequestExecutor()
                .forward(server, event)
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
