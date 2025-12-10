package gg.mylittleplanet.skyblock.planet.exception;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This exception is called when a planet is attempted to be locked, but another
 * server has already locked it and therefore is using it.
 */
public class PlanetLockedException extends PlanetException {

    public PlanetLockedException(@NotNull UUID planetId) {
        super("Planet %s is locked by another server already", planetId);
    }
}