package gg.mylittleplanet.skyblock.server.remote;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

public interface SkyblockRemoteRequestSubscriber<E, R> extends EventSubscriber<E, R> {

    @Override
    default @NotNull CompletableFuture<R> onEvent(@NotNull E e) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_EVENTS,
                String.format("Received remote request event: %s", e)
        );
        return this.onEventInternal(e);
    }

    CompletableFuture<R> onEventInternal(@NotNull E event);
}
