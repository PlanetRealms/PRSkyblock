package com.planetrealms.skyblock.planet.remote.communication.player;

import com.planetrealms.skyblock.planet.remote.communication.PlanetRPCRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This is a base class for events that involve a player on a remote planet.
 */
@Getter
public abstract class PlanetPlayerRPCRequest<T> extends PlanetRPCRequest<T> {
    private final @NotNull UUID playerId;

    public PlanetPlayerRPCRequest(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }
}
