package gg.mylittleplanet.skyblock.planet.exception;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Exception thrown when a planet has not been created yet.
 */
public class PlanetNotCreatedException extends PlanetException {

    public PlanetNotCreatedException(@NotNull UUID planetId) {
        super("Planet %s has not been created yet.", planetId);
    }
}