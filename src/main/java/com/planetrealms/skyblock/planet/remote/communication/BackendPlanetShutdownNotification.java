package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote planet is shut down.
 * This event is used to notify the remote server about the shutdown of a planet.
 */
@Getter
public class BackendPlanetShutdownNotification extends PlanetNotification {
    private final @NotNull RemotePlanetData planetData;

    public BackendPlanetShutdownNotification(@NotNull RemotePlanetData planetData) {
        super(planetData.getPlanetId());
        this.planetData = planetData;
    }
}
