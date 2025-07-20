package gg.mylittleplanet.skyblock.planet.remote.planet.event.player;

import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player sets a warp on a remote planet.
 * This event is used to notify the remote server that a player has set a specific warp point on the planet.
 */
@Getter
public class RemotePlanetPlayerDeletedWarpEvent extends RemotePlanetPlayerEvent {
    private final @NotNull String remoteServer;

    public RemotePlanetPlayerDeletedWarpEvent(@NotNull RemotePlanetData planetData,
                                              @NotNull UUID playerId,
                                              @NotNull String remoteServer) {
        super(planetData, playerId);
        this.remoteServer = remoteServer;
    }
}
