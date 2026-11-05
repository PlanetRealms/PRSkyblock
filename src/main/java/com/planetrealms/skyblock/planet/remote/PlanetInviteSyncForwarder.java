package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.remote.communication.player.invite.PlanetInviteModificationRequest;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** A directed, acknowledged invite cache synchronization operation. */
public final class PlanetInviteSyncForwarder {
    private PlanetInviteSyncForwarder() {
    }

    public static CompletableFuture<Boolean> forward(
            @NotNull String backendId,
            @NotNull PlanetInviteModificationRequest request
    ) {
        return INSTANCE.getCommunicator()
                .forward(backendId, request)
                .whenComplete((applied, error) -> {
                    if (error != null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_INVITE,
                                "Failed to synchronize planet invite with backend " + backendId,
                                error
                        );
                    } else if (!Boolean.TRUE.equals(applied)) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_INVITE,
                                "Backend " + backendId + " did not apply invite update for " + request.getInvite().getPlanetId()
                        );
                    }
                });
    }
}
