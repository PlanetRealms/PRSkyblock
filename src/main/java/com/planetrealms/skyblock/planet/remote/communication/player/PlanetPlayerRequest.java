package com.planetrealms.skyblock.planet.remote.communication.player;

import com.planetrealms.skyblock.planet.remote.communication.PlanetRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public abstract class PlanetPlayerRequest<T> extends PlanetRequest<T> {
    private final @NotNull UUID playerId;

    public PlanetPlayerRequest(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }
}
