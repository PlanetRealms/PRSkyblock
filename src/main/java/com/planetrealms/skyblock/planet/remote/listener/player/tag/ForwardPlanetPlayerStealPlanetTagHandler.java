package com.planetrealms.skyblock.planet.remote.listener.player.tag;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.remote.communication.tag.PlanetStealPlanetTagRequest;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlanetStealPlanetTagRequest.class)
public final class ForwardPlanetPlayerStealPlanetTagHandler implements RequestHandler<PlanetStealPlanetTagRequest, Boolean> {
    @Override
    public CompletableFuture<Boolean> handle(PlanetStealPlanetTagRequest request) {
        return INSTANCE.getPlanetTagService().stealTagLocally(
                request.getPlanetId(),
                request.getOtherPlanetId()
        );
    }
}
