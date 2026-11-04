package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetCreateEvent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

// FIXME planet creation still returns null on failure; handle RPC errors in a separate change.
@PRRequestListener(ForwardPlanetCreateEvent.class)
public class ForwardPlanetCreateHandler implements RequestHandler<ForwardPlanetCreateEvent, RemotePlanetData> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RemotePlanetData> handle(@NotNull ForwardPlanetCreateEvent event) {
        // will create the world and the planet instance
        final PlanetData newPlanetData = new PlanetData(event.getPlayerId(), event.getTemplate());
        return this.planetManager.createNewPlanetInstanceAsync(newPlanetData)
                .<RemotePlanetData>thenCompose(planet -> {
                    // something unexpected happened probably when creating the world
                    if (planet == null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_INSTANCE,
                                "Error while creating new planet instance"
                        );
                        return CompletableFuture.completedFuture(
                                null
                        );
                    }
                    planet.addOnlineMember(event.getPlayerId());

                    return CompletableFuture.completedFuture(
                            RemotePlanetData.of(planet)
                    );
                }).exceptionally(throwable -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Error while creating new planet instance",
                            throwable
                    );
                    return null;
                });
    }
}
