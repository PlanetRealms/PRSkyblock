package gg.mylittleplanet.skyblock.planet.data;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class PlanetLockedException extends Exception {
    private final @NotNull UUID planetId;

    public PlanetLockedException(@NotNull UUID planetId) {
        super("Planet %s is locked by another server already");
        this.planetId = planetId;
    }
}