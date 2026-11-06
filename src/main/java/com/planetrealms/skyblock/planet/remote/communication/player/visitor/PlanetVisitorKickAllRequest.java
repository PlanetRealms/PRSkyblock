package com.planetrealms.skyblock.planet.remote.communication.player.visitor;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

/**
 * Event triggered when all visitors are kicked from a remote planet.
 * This event is used to notify the system that all visitors have been kicked from a specific remote planet world.
 */
@Getter
@NotNullByDefault
public class PlanetVisitorKickAllRequest extends PlanetPlayerRequest<Boolean> {

    public PlanetVisitorKickAllRequest(UUID planetId,
                                       UUID playerId) {
        super(planetId, playerId);
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
