package gg.mylittleplanet.skyblock.planet.exception;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class PlanetLockedException extends PlanetException {

    public PlanetLockedException(@NotNull UUID planetId) {
        super("Planet %s is locked by another server already", planetId);
    }
}