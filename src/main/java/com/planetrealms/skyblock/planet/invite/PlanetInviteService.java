package com.planetrealms.skyblock.planet.invite;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.remote.communication.player.invite.PlanetInviteModificationRequest;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.skyblock.server.remote.RequestContext;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

/**
 * One entry point for applying invite cache changes locally or sending an
 * acknowledged modification to another backend.
 */
public final class PlanetInviteService {
    private final PRSkyblock plugin;
    private final PlanetInvitesManager invitesManager;

    public PlanetInviteService(@NotNull PRSkyblock plugin) {
        this.plugin = plugin;
        this.invitesManager = plugin.getPlanetInvitesManager();
    }

    public @NotNull CompletableFuture<Boolean> synchronize(
            @NotNull String targetServer,
            @NotNull PlanetInviteModificationRequest request
    ) {
        return plugin.getBackendRequestExecutor().execute(
                targetServer,
                request,
                () -> this.applyLocally(request),
                RequestContext.positiveReply(
                        DebugSourceImpl.PLANET_INVITE,
                        "synchronize invite for planet " + request.getInvite().getPlanetId()
                )
        );
    }

    /** Applies the same cache mutation for an incoming RPC or a local call. */
    public @NotNull CompletableFuture<Boolean> applyLocally(
            @NotNull PlanetInviteModificationRequest request
    ) {
        return ForwardRequestExecution.onMainThread(() -> {
            final PlanetInvite invite = request.getInvite();
            switch (request.getModificationType()) {
                case REMOVAL -> invitesManager.removeFromCache(invite);
                case ADDITION -> invitesManager.addToCache(invite);
            }
            return true;
        });
    }
}
