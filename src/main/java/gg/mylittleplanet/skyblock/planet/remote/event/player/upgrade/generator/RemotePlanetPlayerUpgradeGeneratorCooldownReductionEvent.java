package gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.generator;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player upgrades the cooldown speed of generators of their planet on a remote server.
 * This event is used to notify the remote server hosting the planet that a player has upgraded the cooldown speed of generators of the planet
 * so that it can handle it accordingly.
 */
@Getter
public class RemotePlanetPlayerUpgradeGeneratorCooldownReductionEvent extends RemotePlanetPlayerEvent {
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;

    public RemotePlanetPlayerUpgradeGeneratorCooldownReductionEvent(@NotNull UUID planetId,
                                                                    @NotNull UUID playerId,
                                                                    @NotNull String remoteServer) {
        super(planetId, playerId);
        this.remoteServer = remoteServer;
    }
}
