package gg.mylittleplanet.skyblock.planet.remote.event.player.tag;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is fired when a player changes or sets a planet tag on a remote planet.
 * It is used to notify the server about the change so that it can update the planet's data accordingly.
 */
@Getter
public class RemotePlanetPlayerSetPlanetTagEvent extends RemotePlanetPlayerEvent {
    private final @NotNull String tag;
    private final @NotNull String remoteServer;

    public RemotePlanetPlayerSetPlanetTagEvent(@NotNull UUID planetId,
                                               @NotNull UUID playerId,
                                               @NotNull String tag,
                                               @NotNull String remoteServer) {
        super(planetId, playerId);
        this.tag = tag;
        this.remoteServer = remoteServer;
    }
}
