package com.planetrealms.skyblock.planet.remote.communication.player.visitor;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

/**
 * Event triggered when a visitor is banned from visiting a remote planet.
 * This event is used to notify the system that a player has been banned from visiting a specific remote planet world.
 */
@Getter
@NotNullByDefault
public class PlanetVisitorBanRequest extends PlanetPlayerRequest<Boolean> {
    private final UUID bannedVisitorId;

    public PlanetVisitorBanRequest(UUID planetId,
                                   UUID playerId,
                                   UUID bannedVisitorId) {
        super(planetId, playerId);
        this.bannedVisitorId = bannedVisitorId;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
