package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote planet is created.
 * This event is used to notify the remote server about the creation of a new planet.
 */
@Getter
public class PlanetCreateNotification extends PlanetNotification {
    private final @NotNull RemotePlanetData planetData;

    public PlanetCreateNotification(@NotNull RemotePlanetData planetData) {
        super(planetData.getPlanetId());
        this.planetData = planetData;
    }
}
