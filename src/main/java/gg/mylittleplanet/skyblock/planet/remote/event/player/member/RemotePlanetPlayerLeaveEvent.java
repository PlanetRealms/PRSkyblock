package gg.mylittleplanet.skyblock.planet.remote.event.player.member;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player leaves the as a member of a planet which is loaded on a remote server.
 */
@Getter
public class RemotePlanetPlayerLeaveEvent extends RemotePlanetPlayerEvent {
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;

    public RemotePlanetPlayerLeaveEvent(@NotNull UUID planetId, @NotNull UUID playerId, @NotNull String remoteServer) {
        super(planetId, playerId);
        this.remoteServer = remoteServer;
    }
}
