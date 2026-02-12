package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

public interface PlanetEventSubscriber<E> extends EventSubscriber<E, Void> {

    @Override
    default @NotNull Void onEvent(@NotNull E e) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_EVENTS,
                String.format("Received planet event: %s", e)
        );
        this.onEventInternal(e);
        return null;
    }

    void onEventInternal(@NotNull E event);
}
