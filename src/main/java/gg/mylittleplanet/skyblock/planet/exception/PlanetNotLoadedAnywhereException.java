package gg.mylittleplanet.skyblock.planet.exception;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Exception thrown when a planet is not loaded on any server. This might also occur when the planet has not yet been created.
 *
 * @implNote At the time of writing this (24.11.2025) every player who has a planet created will have it loaded straight when he joins the network,
 * to keep it loaded somewhere at all times, although that might change in the future so make sure to handle this exception properly.
 */
public class PlanetNotLoadedAnywhereException extends PlanetException {

    public PlanetNotLoadedAnywhereException(@NotNull UUID planetId) {
        super("Planet %s is not loaded on any server", planetId);
    }
}
