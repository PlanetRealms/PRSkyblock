package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetCreateEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Handles remote planet operations such as creation.
 * Uses RPCs for communicating with another backend server.
 */
public class ForwardPlanetManager {

    public @NotNull CompletableFuture<@Nullable RemotePlanetData> forwardPlanetCreate(@NotNull UUID playerId, @NotNull String server, @NotNull String template) {
        final ForwardPlanetCreateEvent event = new ForwardPlanetCreateEvent(playerId, template);

        return INSTANCE.getRemoteEventBus()
                .postAndWaitForResponse(
                        event,
                        server
                )
                .thenCompose(response -> CompletableFuture.completedFuture(response.getPlanetData()))
                .exceptionally(ex -> {
                    ex.printStackTrace();
                    return null;
                });
    }
}
