package com.planetrealms.skyblock.planet.remote.listener.player.tag;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.remote.communication.tag.PlanetSetPlanetTagRequest;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** Incoming RPC adapter. The domain service owns persistence and thread scheduling. */
@PRRequestListener(PlanetSetPlanetTagRequest.class)
public final class PlanetSetPlanetTagRequestHandler implements RequestHandler<PlanetSetPlanetTagRequest, Boolean> {
    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull PlanetSetPlanetTagRequest request) {
        return INSTANCE.getPlanetTagService().setTagLocally(
                request.getPlanetId(),
                request.getTag()
        );
    }
}
