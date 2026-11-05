package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote planet is loaded.
 * This event is used to notify the remote server about the loading of a planet.
 */
@Getter
public class PlanetLoadNotification extends PlanetNotification {
    private final @NotNull RemotePlanetData planetData;

    public PlanetLoadNotification(@NotNull RemotePlanetData planetData) {
        super(planetData.getPlanetId());
        this.planetData = planetData;
    }
}
