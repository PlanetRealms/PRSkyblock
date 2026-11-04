package com.planetrealms.skyblock.planet.remote.event.player;

import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public abstract class ForwardPlanetPlayerEvent<T> extends ForwardPlanetEvent<T> {
    private final @NotNull UUID playerId;

    public ForwardPlanetPlayerEvent(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }
}
