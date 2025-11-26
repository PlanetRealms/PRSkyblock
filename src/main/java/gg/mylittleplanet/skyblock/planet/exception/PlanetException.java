package gg.mylittleplanet.skyblock.planet.exception;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public abstract class PlanetException extends Exception {
    private final @NotNull UUID planetId;

    public PlanetException(@NotNull UUID planetId) {
        super();
        this.planetId = planetId;
    }

    public PlanetException(@NotNull String message, @NotNull UUID planetId) {
        super(message);
        this.planetId = planetId;
    }

    public PlanetException(@NotNull String message, @NotNull Throwable cause, @NotNull UUID planetId) {
        super(message, cause);
        this.planetId = planetId;
    }

    public PlanetException(@NotNull Throwable cause, @NotNull UUID planetId) {
        super(cause);
        this.planetId = planetId;
    }

    protected PlanetException(@NotNull String message, @NotNull Throwable cause, boolean enableSuppression, boolean writableStackTrace, @NotNull UUID planetId) {
        super(message, cause, enableSuppression, writableStackTrace);
        this.planetId = planetId;
    }
}
