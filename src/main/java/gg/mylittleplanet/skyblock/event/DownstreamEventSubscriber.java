package gg.mylittleplanet.skyblock.event;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

// FIXME this does not seem to be done on proxy for upstream events, so no logging there???
public interface DownstreamEventSubscriber<E> extends EventSubscriber<E> {

    @Override
    default void onEvent(@NotNull E e) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_EVENTS,
                String.format("Received downstream event: %s", e)
        );
        this.onEventInternal(e);
    }

    void onEventInternal(@NotNull E event);
}
