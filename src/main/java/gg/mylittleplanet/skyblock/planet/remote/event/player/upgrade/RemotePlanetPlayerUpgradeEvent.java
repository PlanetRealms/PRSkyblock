package gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is called when a player upgrades a planet, and the
 * planet needs to be notified to handle the upgrade.
 */
@Getter
public class RemotePlanetPlayerUpgradeEvent extends RemotePlanetPlayerEvent {
    // The server the planet is currently loaded on
    private final @NotNull String remoteServer;
    private final @NotNull PlanetUpgrade planetUpgrade;

    public RemotePlanetPlayerUpgradeEvent(@NotNull UUID planetId,
                                          @NotNull UUID playerId,
                                          @NotNull String remoteServer,
                                          @NotNull PlanetUpgrade planetUpgrade) {
        super(planetId, playerId);
        this.remoteServer = remoteServer;
        this.planetUpgrade = planetUpgrade;
    }
}
