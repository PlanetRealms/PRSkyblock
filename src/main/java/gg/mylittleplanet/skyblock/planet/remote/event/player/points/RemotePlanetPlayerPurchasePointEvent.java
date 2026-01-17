package gg.mylittleplanet.skyblock.planet.remote.event.player.points;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player purchases a point for their planet on a remote server.
 * This event is used to notify the remote server hosting the planet that a player has bought a point
 * so that it can handle it accordingly.
 */
@Getter
public class RemotePlanetPlayerPurchasePointEvent extends RemotePlanetPlayerEvent {
    private final int pointsPurchased;

    public RemotePlanetPlayerPurchasePointEvent(@NotNull UUID planetId,
                                                @NotNull UUID playerId,
                                                int pointsPurchased) {
        super(planetId, playerId);
        this.pointsPurchased = pointsPurchased;
    }
}
