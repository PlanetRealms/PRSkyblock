package com.planetrealms.skyblock.planet.remote.event.advertisement;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class ForwardPlanetAdvertisementBidEvent extends ForwardPlanetEvent<Boolean> {
    private final long bidIncrement;

    public ForwardPlanetAdvertisementBidEvent(@NotNull UUID planetId, long bidIncrement) {
        super(planetId);
        this.bidIncrement = bidIncrement;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}