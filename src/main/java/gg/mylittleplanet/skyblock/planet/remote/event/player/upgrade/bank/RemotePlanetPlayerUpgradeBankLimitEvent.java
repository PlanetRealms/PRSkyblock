package gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.bank;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player upgrades the limit of bank balance of their planet on a remote server.
 * This event is used to notify the remote server hosting the planet that a player has upgraded the bank balance limit of the planet
 * so that it can handle it accordingly.
 */
@Getter
public class RemotePlanetPlayerUpgradeBankLimitEvent extends RemotePlanetPlayerEvent {
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;

    public RemotePlanetPlayerUpgradeBankLimitEvent(@NotNull UUID planetId,
                                                   @NotNull UUID playerId,
                                                   @NotNull String remoteServer) {
        super(planetId, playerId);
        this.remoteServer = remoteServer;
    }
}
