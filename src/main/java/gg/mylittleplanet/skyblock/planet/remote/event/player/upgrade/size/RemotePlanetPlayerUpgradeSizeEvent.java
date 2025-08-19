package gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.size;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player upgrades the size of their planet on a remote server.
 * This event is used to notify the remote server hosting the planet that a player has upgraded the size of the planet
 * so that it can handle it accordingly.
 */
@Getter
public class RemotePlanetPlayerUpgradeSizeEvent extends RemotePlanetPlayerEvent {
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;

    public RemotePlanetPlayerUpgradeSizeEvent(@NotNull UUID planetId,
                                              @NotNull UUID playerId,
                                              @NotNull String remoteServer) {
        super(planetId, playerId);
        this.remoteServer = remoteServer;
    }
}
