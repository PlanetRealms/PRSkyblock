package com.planetrealms.skyblock.planet.remote.listener.player;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerChangePlanetSettingRequest;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** RPC adapter; the authoritative setting mutation lives in PlanetSettingService. */
@PRRequestListener(PlanetPlayerChangePlanetSettingRequest.class)
@NotNullByDefault
public final class PlanetPlayerChangePlanetSettingRequestHandler
        implements RequestHandler<PlanetPlayerChangePlanetSettingRequest, Boolean> {
    @Override
    public CompletableFuture<Boolean> handle(PlanetPlayerChangePlanetSettingRequest request) {
        return INSTANCE.getPlanetSettingService().applyLocally(request);
    }
}
