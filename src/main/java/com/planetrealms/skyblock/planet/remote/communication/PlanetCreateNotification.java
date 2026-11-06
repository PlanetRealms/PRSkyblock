package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * Event triggered when a remote planet is created.
 * This event is used to notify the remote server about the creation of a new planet.
 */
@Getter
@NotNullByDefault
public class PlanetCreateNotification extends PlanetNotification {
    private final RemotePlanetData planetData;

    public PlanetCreateNotification(RemotePlanetData planetData) {
        super(planetData.getPlanetId());
        this.planetData = planetData;
    }
}
