package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote planet is created.
 * This event is used to notify the remote server about the creation of a new planet.
 */
@Getter
public class RemotePlanetCreateEvent extends RemotePlanetEvent {
    private final @NotNull RemotePlanetData planetData;

    public RemotePlanetCreateEvent(@NotNull RemotePlanetData planetData) {
        super(planetData.getPlanetId());
        this.planetData = planetData;
    }
}
