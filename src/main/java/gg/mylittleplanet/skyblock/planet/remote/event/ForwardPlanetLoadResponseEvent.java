package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * This event is fired as a response to the origin server that sent a ForwardPlanetLoadEvent.
 */
@Getter
public class ForwardPlanetLoadResponseEvent extends RemotePlanetEvent {
    private final @Nullable RemotePlanetData planetData;

    public ForwardPlanetLoadResponseEvent(@NotNull UUID planetId,
                                          @Nullable RemotePlanetData planetData) {
        super(planetId);
        this.planetData = planetData;
    }
}
