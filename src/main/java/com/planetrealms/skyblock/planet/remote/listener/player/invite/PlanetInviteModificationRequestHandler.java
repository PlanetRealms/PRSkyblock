package com.planetrealms.skyblock.planet.remote.listener.player.invite;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.remote.communication.player.invite.PlanetInviteModificationRequest;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** Incoming RPC adapter; the domain service is also used for local calls. */
@PRRequestListener(PlanetInviteModificationRequest.class)
public final class PlanetInviteModificationRequestHandler implements RequestHandler<PlanetInviteModificationRequest, Boolean> {
    @Override
    public CompletableFuture<Boolean> handle(PlanetInviteModificationRequest request) {
        return INSTANCE.getPlanetInviteService().applyLocally(request);
    }
}
