package gg.mylittleplanet.skyblock.planet.remote.planet.event.player;

import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player is kicked from a remote planet.
 * This event is used to notify the system that a player has been removed from a specific remote planet.
 */
@Getter
public class RemotePlanetPlayerKickEvent extends RemotePlanetPlayerEvent {
    private final @NotNull String remoteServer;
    private final @NotNull UUID kickedPlayerId;

    public RemotePlanetPlayerKickEvent(@NotNull RemotePlanetData planetData,
                                       @NotNull UUID playerId,
                                       @NotNull UUID kickedPlayerId,
                                       @NotNull String remoteServer) {
        super(planetData, playerId);
        this.kickedPlayerId = kickedPlayerId;
        this.remoteServer = remoteServer;
    }
}
