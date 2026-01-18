package gg.mylittleplanet.skyblock.planet.remote.event.player.visitor;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a visitor is banned from visiting a remote planet.
 * This event is used to notify the system that a player has been banned from visiting a specific remote planet world.
 */
@Getter
public class RemotePlanetVisitorBanEvent extends RemotePlanetPlayerEvent {
    // FIXME this! search
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;
    private final @NotNull UUID bannedVisitorId;

    public RemotePlanetVisitorBanEvent(@NotNull UUID planetId,
                                       @NotNull UUID playerId,
                                       @NotNull UUID bannedVisitorId,
                                       @NotNull String remoteServer) {
        super(planetId, playerId);
        this.bannedVisitorId = bannedVisitorId;
        this.remoteServer = remoteServer;
    }
}
