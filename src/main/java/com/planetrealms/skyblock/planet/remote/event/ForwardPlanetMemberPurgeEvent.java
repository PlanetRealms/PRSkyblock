package com.planetrealms.skyblock.planet.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Removes a purged player from the planet hosted on another server.
 */
@Getter
public class ForwardPlanetMemberPurgeEvent extends RemotePlanetRPCEvent<Boolean> {
    private final @NotNull UUID playerId;

    public ForwardPlanetMemberPurgeEvent(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId);
        this.playerId = playerId;
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
