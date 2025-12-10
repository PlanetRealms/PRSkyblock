package gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is sent back to a server, as a callback for an upgrade.
 */
@Getter
public class RemotePlanetPlayerUpgradeHandledEvent extends RemotePlanetPlayerEvent {
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;
    private final @NotNull PlanetUpgrade upgrade;
    private final boolean upgradeSuccessful;

    public RemotePlanetPlayerUpgradeHandledEvent(@NotNull UUID planetId,
                                                 @NotNull UUID playerId,
                                                 @NotNull String remoteServer,
                                                 @NotNull PlanetUpgrade upgrade,
                                                 boolean upgradeSuccessful) {
        super(planetId, playerId);
        this.remoteServer = remoteServer;
        this.upgrade = upgrade;
        this.upgradeSuccessful = upgradeSuccessful;
    }
}
