package com.planetrealms.skyblock.planet.invite;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.remote.communication.player.invite.PlanetInviteModificationRequest;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.skyblock.server.remote.RequestContext;
import com.planetrealms.toolkit.task.TaskScheduler;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;

/**
 * One entry point for applying invite cache changes locally or sending an
 * acknowledged modification to another backend.
 */
@NotNullByDefault
public final class PlanetInviteService {
    private final PRSkyblock plugin;
    private final TaskScheduler taskScheduler;
    private final BackendRequestExecutor requestExecutor;
    private final PlanetInvitesManager invitesManager;

    public PlanetInviteService(PRSkyblock plugin) {
        this.plugin = plugin;
        this.taskScheduler = plugin.getTaskScheduler();
        this.requestExecutor = plugin.getBackendRequestExecutor();
        this.invitesManager = plugin.getPlanetInvitesManager();
    }

    public CompletableFuture<Boolean> synchronize(
            String targetServer,
            PlanetInviteModificationRequest request
    ) {
        return requestExecutor.execute(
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
    public CompletableFuture<Boolean> applyLocally(
            PlanetInviteModificationRequest request
    ) {
        return taskScheduler.supplySync(plugin, () -> {
            final PlanetInvite invite = request.getInvite();
            switch (request.getModificationType()) {
                case REMOVAL -> invitesManager.removeFromCache(invite);
                case ADDITION -> invitesManager.addToCache(invite);
            }
            return true;
        });
    }
}
