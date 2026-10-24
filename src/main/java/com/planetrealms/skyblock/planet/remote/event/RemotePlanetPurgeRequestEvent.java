package com.planetrealms.skyblock.planet.remote.event;

import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Asks the planet host to purge its world and persistent data, with an acknowledgement.
 */
public class RemotePlanetPurgeRequestEvent extends RemotePlanetRPCEvent<Boolean> {
    public RemotePlanetPurgeRequestEvent(@NotNull UUID planetId) {
        super(planetId);
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
