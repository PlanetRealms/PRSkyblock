package gg.mylittleplanet.skyblock.planet.remote.event.player.member;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player joins a remote planet.
 * This event is used to notify the remote server that a player wants to warp to a specific planet.
 */
@Getter
public class RemotePlanetPlayerWarpEvent extends RemotePlanetPlayerEvent {
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;

    public RemotePlanetPlayerWarpEvent(@NotNull UUID planetId,
                                       @NotNull UUID playerId,
                                       @NotNull String remoteServer) {
        super(planetId, playerId);
        this.remoteServer = remoteServer;
    }
}
