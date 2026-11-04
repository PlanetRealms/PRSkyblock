package com.planetrealms.skyblock.planet.remote.listener.player.member;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.event.player.member.ForwardPlanetPlayerLeaveEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.cmd.sub.PlanetLeaveCmdExecutor.handlePlayerLeavePlanet;

@PRRequestListener(ForwardPlanetPlayerLeaveEvent.class)
public class ForwardPlanetPlayerLeaveHandler implements RequestHandler<ForwardPlanetPlayerLeaveEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlanetPlayerLeaveEvent request) {
        try {
            return CompletableFuture.completedFuture(this.execute(request));
        } catch (Exception error) {
            return CompletableFuture.failedFuture(error);
        }
    }

    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    private boolean execute(@NotNull ForwardPlanetPlayerLeaveEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        // if the planet is handled here, we can remove the player from the planet data here
        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not handle player leave for planet " + planetId + " because planet data is null in cache"
            );
            return false;
        }

        handlePlayerLeavePlanet(planetData, playerId);
        return true;
    }
}