package com.planetrealms.skyblock.server.remote;

import com.planetrealms.protocol.communication.ForwardRequest;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Sends a directed Boolean RPC while observing both transport failures and
 * explicit negative replies. A successfully delivered request can still fail
 * at the destination; neither case should be silently discarded.
 *
 * The returned future retains its failure state and can be composed by callers.
 */
public final class ForwardRequestMonitor {
    private ForwardRequestMonitor() {
    }

    public static @NotNull CompletableFuture<Boolean> forward(
            @NotNull String targetServer,
            @NotNull ForwardRequest<Boolean> request,
            @NotNull DebugSourceImpl source,
            @NotNull String description
    ) {
        return INSTANCE.getCommunicator()
                .forward(targetServer, request)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        DEBUG_LOGGER.error(
                                source,
                                "Forwarded " + description + " to " + targetServer + " failed",
                                error
                        );
                    } else if (!Boolean.TRUE.equals(result)) {
                        DEBUG_LOGGER.error(
                                source,
                                "Forwarded " + description + " to " + targetServer + " was rejected"
                        );
                    }
                });
    }
}
