package com.planetrealms.skyblock.planet.remote.event.advertisement;

import com.planetrealms.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Replicate a single increment to the bid state of every other backend.
 * RabbitMessageBus suppresses delivery to the originating instance.
 */
@Getter
public final class RemotePlanetAdvertisementBidEvent extends RemotePlanetEvent {
    private final long bidIncrement;

    public RemotePlanetAdvertisementBidEvent(@NotNull UUID planetId, long bidIncrement) {
        super(planetId);
        this.bidIncrement = bidIncrement;
    }
}
