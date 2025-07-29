package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote planet is loaded.
 * This event is used to notify the remote server about the loading of a planet.
 */
@Getter
public class RemotePlanetLoadEvent extends RemotePlanetEvent {
    private final @NotNull RemotePlanetData planetData;

    public RemotePlanetLoadEvent(@NotNull RemotePlanetData planetData) {
        super(planetData.getPlanetId());
        this.planetData = planetData;
    }
}
