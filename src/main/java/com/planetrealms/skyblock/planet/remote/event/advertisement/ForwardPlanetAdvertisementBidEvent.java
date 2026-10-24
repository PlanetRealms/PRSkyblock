package com.planetrealms.skyblock.planet.remote.event.advertisement;

import com.planetrealms.skyblock.planet.remote.event.RemotePlanetEvent;
import com.planetrealms.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class ForwardPlanetAdvertisementBidEvent extends RemotePlanetEvent {
    private final long bidIncrement;

    public ForwardPlanetAdvertisementBidEvent(@NotNull UUID planetId, long bidIncrement) {
        super(planetId);
        this.bidIncrement = bidIncrement;
    }
}