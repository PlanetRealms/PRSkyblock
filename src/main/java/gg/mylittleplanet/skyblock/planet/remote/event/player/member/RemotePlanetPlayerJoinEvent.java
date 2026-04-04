package gg.mylittleplanet.skyblock.planet.remote.event.player.member;

import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Event triggered when a player from a remote planet tries to join a planet.
 * This event is used to handle player join actions on remote planets.
 */
@Getter
public class RemotePlanetPlayerJoinEvent extends RemotePlanetPlayerEvent {
    private final @Nullable LocationData teleportLocation;

    // FIXME never called thus listener never used!
    public RemotePlanetPlayerJoinEvent(@NotNull UUID planetId,
                                       @NotNull UUID playerId,
                                       @Nullable LocationData teleportLocation) {
        super(planetId, playerId);
        this.teleportLocation = teleportLocation;
    }
}
