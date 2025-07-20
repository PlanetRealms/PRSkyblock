package gg.mylittleplanet.skyblock.planet.remote.planet.event.player;

import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player joins a remote planet.
 * This event is used to notify the remote server that a player wants to warp to a specific planet.
 */
@Getter
public class RemotePlanetPlayerWarpEvent extends RemotePlanetPlayerEvent {
    private final @NotNull String targetServer;

    public RemotePlanetPlayerWarpEvent(@NotNull RemotePlanetData planetData,
                                       @NotNull UUID playerId,
                                       @NotNull String targetServer) {
        super(planetData, playerId);
        this.targetServer = targetServer;
    }
}
