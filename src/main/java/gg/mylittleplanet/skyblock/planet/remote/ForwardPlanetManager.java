package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetLoadEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Handles remote planet operations such as creation.
 * Uses RPCs for communicating with another backend server.
 */
public class ForwardPlanetManager {

    public @NotNull CompletableFuture<@Nullable RemotePlanetData> forwardPlanetCreate(@NotNull UUID playerId, @NotNull String server, @NotNull String template) {
        final ForwardPlanetCreateEvent event = new ForwardPlanetCreateEvent(playerId, template);

        return INSTANCE.getRemoteEventBus()
                .postToServerAndWaitForResponse(event, server)
                .thenCompose(response -> CompletableFuture.completedFuture(response.getPlanetData()))
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_ACTION,
                            "Unable to forward planet creation",
                            ex
                    );
                    // FIXME IDE warning
                    return null;
                });
    }

    public @NotNull CompletableFuture<@Nullable RemotePlanetData> forwardPlanetLoad(@NotNull UUID planetId, @NotNull String server) {
        final ForwardPlanetLoadEvent event = new ForwardPlanetLoadEvent(planetId);

        return INSTANCE.getRemoteEventBus()
                .postToServerAndWaitForResponse(event, server)
                .thenCompose(response -> CompletableFuture.completedFuture(response.getPlanetData()))
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_ACTION,
                            "Unable to forward planet loading",
                            ex
                    );
                    // FIXME IDE warning
                    return null;
                });
    }
}
