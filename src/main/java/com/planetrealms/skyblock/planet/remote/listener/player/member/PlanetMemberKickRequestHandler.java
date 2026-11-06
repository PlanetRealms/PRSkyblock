package com.planetrealms.skyblock.planet.remote.listener.player.member;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetMemberKickRequest;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlanetMemberKickRequest.class)
public final class PlanetMemberKickRequestHandler implements RequestHandler<PlanetMemberKickRequest, Boolean> {
    @Override
    public CompletableFuture<Boolean> handle(PlanetMemberKickRequest request) {
        return INSTANCE.getPlanetMemberKickService().applyLocally(request);
    }
}
