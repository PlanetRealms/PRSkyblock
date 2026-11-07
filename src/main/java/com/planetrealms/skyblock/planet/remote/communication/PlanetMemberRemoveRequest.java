package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Removes a player from the planet hosted on another server.
 */
@Getter
@NotNullByDefault
public class PlanetMemberRemoveRequest extends PlanetPlayerRequest<Boolean> {

    public PlanetMemberRemoveRequest(UUID planetId, UUID playerId) {
        super(planetId, playerId);
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
