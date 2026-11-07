package com.planetrealms.skyblock.planet.remote.communication;

import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Asks the planet host to purge its world and persistent data, with an acknowledgement.
 */
@NotNullByDefault
public class PlanetPurgeRequest extends PlanetRequest<Boolean> {
    public PlanetPurgeRequest(UUID planetId) {
        super(planetId);
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
