package com.planetrealms.skyblock.planet.remote.communication.advertisement;

import com.planetrealms.skyblock.planet.remote.communication.PlanetNotification;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Replicate a single increment to the bid state of every other backend.
 * RabbitMessageBus suppresses delivery to the originating instance.
 */
@Getter
public final class PlanetAdvertisementBidNotification extends PlanetNotification {
    private final long bidIncrement;

    public PlanetAdvertisementBidNotification(@NotNull UUID planetId, long bidIncrement) {
        super(planetId);
        this.bidIncrement = bidIncrement;
    }
}
