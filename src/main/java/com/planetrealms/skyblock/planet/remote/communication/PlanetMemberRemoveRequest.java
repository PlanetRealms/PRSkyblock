package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Removes a player from the planet hosted on another server.
 */
@Getter
public class PlanetMemberRemoveRequest extends PlanetPlayerRequest<Boolean> {

    public PlanetMemberRemoveRequest(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId, playerId);
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
