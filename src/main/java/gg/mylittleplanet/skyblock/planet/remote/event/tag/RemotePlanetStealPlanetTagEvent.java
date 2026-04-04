package gg.mylittleplanet.skyblock.planet.remote.event.tag;

import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is fired when another planet takes the tag of some inactive remote planet.
 * It is used to notify the server about the change so that it can update the planet's data accordingly.
 */
@Getter
// FIXME create RPC and use it!
public class RemotePlanetStealPlanetTagEvent extends RemotePlanetEvent {
    // the planet which will now own the tag
    private final @NotNull UUID otherPlanetId;
    private final @NotNull String targetServer;

    public RemotePlanetStealPlanetTagEvent(@NotNull UUID planetId,
                                           @NotNull UUID otherPlanetId,
                                           @NotNull String targetServer) {
        super(planetId);
        this.otherPlanetId = otherPlanetId;
        this.targetServer = targetServer;
    }
}
