package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.event.EventSubscriber;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

public interface PlanetEventSubscriber<E> extends EventSubscriber<E, Void> {

    @Override
    default Void onEvent(@NotNull E e) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_EVENTS,
                String.format("Received planet event: %s", e)
        );
        this.onEventInternal(e);
        return null;
    }

    void onEventInternal(@NotNull E event);
}
