package com.planetrealms.skyblock.planet.remote.listener.player.tag;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.event.tag.ForwardPlanetSetPlanetTagEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetSetPlanetTagEvent.class)
public class ForwardPlanetSetPlanetTagHandler implements RequestHandler<ForwardPlanetSetPlanetTagEvent, Boolean> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull ForwardPlanetSetPlanetTagEvent event) {
        return ForwardRequestExecution.onMainThread(() -> this.execute(event));
    }

    private boolean execute(@NotNull ForwardPlanetSetPlanetTagEvent event) {
        final UUID planetId = event.getPlanetId();
        final String tag = event.getTag();

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not set planet tag for planet " + planetId + " because planet data is null in cache"
            );
            return false;
        }

        planetDataManager.setPlanetTag(planetData, tag);
        return true;
    }
}
