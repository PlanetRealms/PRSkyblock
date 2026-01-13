package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

public interface PlanetEventSubscriber<E> extends EventSubscriber<E> {

    @Override
    default void onEvent(@NotNull E e) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_EVENTS,
                String.format("Received planet event: %s", e)
        );
        this.onEventInternal(e);
    }

    void onEventInternal(@NotNull E event);
}
