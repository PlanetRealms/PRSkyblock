package gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.size;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player has successfully upgraded the size of their planet on a remote server.
 * This event is used to notify the server from where the player sent the upgrade request that the upgrade has been handled successfully
 * on the remote server.
 * It acts as a sort of callback to the original server to inform it of the outcome of the upgrade request.
 */
// FIXME upgrade events can be reduced to one event with an enum for the type of upgrade. This is a callback event and that can be only one as well
@Getter
public class RemotePlanetPlayerUpgradeSizeHandledEvent extends RemotePlanetPlayerEvent {
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;
    private final boolean upgradeSuccessful;

    public RemotePlanetPlayerUpgradeSizeHandledEvent(@NotNull UUID planetId,
                                                     @NotNull UUID playerId,
                                                     @NotNull String remoteServer,
                                                     boolean upgradeSuccessful) {
        super(planetId, playerId);
        this.remoteServer = remoteServer;
        this.upgradeSuccessful = upgradeSuccessful;
    }
}
