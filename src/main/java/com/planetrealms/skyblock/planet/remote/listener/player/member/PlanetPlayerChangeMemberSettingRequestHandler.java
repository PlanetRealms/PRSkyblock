package com.planetrealms.skyblock.planet.remote.listener.player.member;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetPlayerChangeMemberSettingRequest;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** RPC adapter; the authoritative mutation lives in PlanetMemberSettingService. */
@PRRequestListener(PlanetPlayerChangeMemberSettingRequest.class)
@NotNullByDefault
public final class PlanetPlayerChangeMemberSettingRequestHandler
        implements RequestHandler<PlanetPlayerChangeMemberSettingRequest, Boolean> {
    @Override
    public CompletableFuture<Boolean> handle(PlanetPlayerChangeMemberSettingRequest request) {
        return INSTANCE.getPlanetMemberSettingService().applyLocally(request);
    }
}
