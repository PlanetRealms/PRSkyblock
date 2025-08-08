package gg.mylittleplanet.skyblock.planet.remote.event.player.member;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player sets a home on a remote planet.
 * This event is used to notify the remote server that a player has set a specific home point on the planet.
 */
@Getter
public class RemotePlanetPlayerSetHomeEvent extends RemotePlanetPlayerEvent {
    private final @NotNull LocationData homeLocation;

    public RemotePlanetPlayerSetHomeEvent(@NotNull UUID planetId,
                                          @NotNull UUID playerId,
                                          @NotNull LocationData homeLocation) {
        super(planetId, playerId);
        this.homeLocation = homeLocation;
    }
}
