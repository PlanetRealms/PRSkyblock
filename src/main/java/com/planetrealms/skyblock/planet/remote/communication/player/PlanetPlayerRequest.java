package com.planetrealms.skyblock.planet.remote.communication.player;

import com.planetrealms.skyblock.planet.remote.communication.PlanetRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

@Getter
@NotNullByDefault
public abstract class PlanetPlayerRequest<T> extends PlanetRequest<T> {
    private final UUID playerId;

    public PlanetPlayerRequest(UUID planetId, UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }
}
