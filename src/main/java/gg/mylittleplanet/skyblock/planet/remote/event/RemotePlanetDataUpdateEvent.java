package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when the {@link PlanetData} of a remote planet is updated.
 * This event is used to notify the remote server about changes in the planet's data and
 * should be used to synchronize the planet's state across different servers.
 */
@Getter
public class RemotePlanetDataUpdateEvent extends RemotePlanetEvent {
    private final @NotNull RemotePlanetData planetData;

    public RemotePlanetDataUpdateEvent(@NotNull RemotePlanetData planetData) {
        super(planetData.getPlanetId());
        this.planetData = planetData;
    }

    public RemotePlanetDataUpdateEvent(@NotNull String instanceId, @NotNull RemotePlanetData planetData) {
        super(instanceId, planetData.getPlanetId());
        this.planetData = planetData;
    }
}
