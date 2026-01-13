package gg.mylittleplanet.skyblock.server.proxy.backend_bound;

import gg.mylittleplanet.event.EventSubscriber;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

public interface ProxyBackendBoundEventSubscriber<E> extends EventSubscriber<E> {

    @Override
    default void onEvent(@NotNull E e) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_EVENTS,
                String.format("Received proxy backend-bound event: %s", e)
        );
        this.onEventInternal(e);
    }

    void onEventInternal(@NotNull E event);
}
