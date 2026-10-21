package com.planetrealms.skyblock.planet.remote.event;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Broadcast after the host has permanently deleted a planet.
 */
public class RemotePlanetPurgeEvent extends RemotePlanetEvent {
    public RemotePlanetPurgeEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
