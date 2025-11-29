package gg.mylittleplanet.skyblock.planet.remote.event.player.tag;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is fired when another planet takes the tag of some inactive remote planet.
 * It is used to notify the server about the change so that it can update the planet's data accordingly.
 */
@Getter
public class RemotePlanetPlayerStealPlanetTagEvent extends RemotePlanetPlayerEvent {
    private final @NotNull String remoteServer;
    // the planet which will now own the tag
    private final @NotNull UUID otherPlanetId;

    public RemotePlanetPlayerStealPlanetTagEvent(@NotNull UUID planetId,
                                                 @NotNull UUID playerId,
                                                 @NotNull String remoteServer,
                                                 @NotNull UUID otherPlanetId) {
        super(planetId, playerId);
        this.remoteServer = remoteServer;
        this.otherPlanetId = otherPlanetId;
    }
}
