package com.planetrealms.skyblock.planet.remote.listener.player.invite;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.planet.remote.communication.player.invite.PlanetInviteModificationRequest;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlanetInviteModificationRequest.class)
public final class PlanetInviteModificationRequestHandler implements RequestHandler<PlanetInviteModificationRequest, Boolean> {
    private final PlanetInvitesManager invitesManager = INSTANCE.getPlanetInvitesManager();

    @Override
    public CompletableFuture<Boolean> handle(PlanetInviteModificationRequest request) {
        return ForwardRequestExecution.onMainThread(() -> {
            final PlanetInvite invite = request.getInvite();
            switch (request.getModificationType()) {
                case REMOVAL -> this.invitesManager.removeFromCache(invite);
                case ADDITION -> this.invitesManager.addToCache(invite);
            }
            return true;
        });
    }
}
