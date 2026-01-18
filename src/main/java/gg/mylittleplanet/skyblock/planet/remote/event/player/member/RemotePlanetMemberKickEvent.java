package gg.mylittleplanet.skyblock.planet.remote.event.player.member;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player is kicked from a remote planet.
 * This event is used to notify the system that a player has been removed from a specific remote planet.
 */
@Getter
public class RemotePlanetMemberKickEvent extends RemotePlanetPlayerEvent {
    // FIXME this! search
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;
    private final @NotNull UUID kickedPlayerId;

    public RemotePlanetMemberKickEvent(@NotNull UUID planetId,
                                       @NotNull UUID playerId,
                                       @NotNull UUID kickedPlayerId,
                                       @NotNull String remoteServer) {
        super(planetId, playerId);
        this.kickedPlayerId = kickedPlayerId;
        this.remoteServer = remoteServer;
    }
}
