package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote planet is shut down.
 * This event is used to notify the remote server about the shutdown of a planet.
 */
@Getter
public class RemotePlanetShutdownEvent extends RemotePlanetEvent {
    private final @NotNull RemotePlanetData planetData;

    public RemotePlanetShutdownEvent(@NotNull RemotePlanetData planetData) {
        super(planetData.getPlanetId());
        this.planetData = planetData;
    }
}
