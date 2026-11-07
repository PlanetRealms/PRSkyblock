package com.planetrealms.skyblock.planet.remote.communication;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Broadcast after the host has permanently deleted a planet.
 */
public class PlanetPurgeNotification extends PlanetNotification {
    public PlanetPurgeNotification(@NotNull UUID planetId) {
        super(planetId);
    }
}
