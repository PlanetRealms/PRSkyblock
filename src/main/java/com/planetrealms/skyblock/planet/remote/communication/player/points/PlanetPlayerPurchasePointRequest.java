package com.planetrealms.skyblock.planet.remote.communication.player.points;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

/**
 * Event triggered when a player purchases a point for their planet on a remote server.
 * This event is used to notify the remote server hosting the planet that a player has bought a point
 * so that it can handle it accordingly.
 */
@Getter
@NotNullByDefault
public class PlanetPlayerPurchasePointRequest extends PlanetPlayerRequest<Boolean> {
    private final int pointsPurchased;

    public PlanetPlayerPurchasePointRequest(UUID planetId,
                                            UUID playerId,
                                            int pointsPurchased) {
        super(planetId, playerId);
        this.pointsPurchased = pointsPurchased;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
