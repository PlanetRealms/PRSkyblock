package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when the {@link PlanetData} of a remote planet is updated.
 * This event is used to notify the remote server about changes in the planet's data and
 * should be used to synchronize the planet's state across different servers.
 */
@Getter
public class PlanetDataUpdateNotification extends PlanetNotification {
    private final @NotNull RemotePlanetData planetData;

    public PlanetDataUpdateNotification(@NotNull RemotePlanetData planetData) {
        super(planetData.getPlanetId());
        this.planetData = planetData;
    }
}
