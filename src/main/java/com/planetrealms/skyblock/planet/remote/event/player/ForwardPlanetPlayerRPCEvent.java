package com.planetrealms.skyblock.planet.remote.event.player;

import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetRPCEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This is a base class for events that involve a player on a remote planet.
 */
@Getter
public abstract class ForwardPlanetPlayerRPCEvent<T> extends ForwardPlanetRPCEvent<T> {
    private final @NotNull UUID playerId;

    public ForwardPlanetPlayerRPCEvent(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }
}
