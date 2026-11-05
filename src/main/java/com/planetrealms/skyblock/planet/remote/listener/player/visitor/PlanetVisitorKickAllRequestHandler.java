package com.planetrealms.skyblock.planet.remote.listener.player.visitor;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.sub.visitor.PlanetVisitorKickAllCmdExecutor;
import com.planetrealms.skyblock.planet.remote.communication.player.visitor.PlanetVisitorKickAllRequest;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlanetVisitorKickAllRequest.class)
public class PlanetVisitorKickAllRequestHandler implements RequestHandler<PlanetVisitorKickAllRequest, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(PlanetVisitorKickAllRequest request) {
        return ForwardRequestExecution.onMainThread(() -> this.execute(request));
    }

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    private boolean execute(@NotNull PlanetVisitorKickAllRequest event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        final PlanetInstance planetInstance = planetManager.get(planetId);
        if (planetInstance == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INSTANCE,
                    "Could not kick all visitors from planet " + planetId + " because planet instance is null in cache"
            );
            return false;
        }

        PlanetVisitorKickAllCmdExecutor.handleKickAll(
                planetInstance,
                playerId
        );
        return true;
    }
}