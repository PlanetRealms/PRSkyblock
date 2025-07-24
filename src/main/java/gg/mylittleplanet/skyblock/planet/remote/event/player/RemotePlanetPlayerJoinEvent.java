package gg.mylittleplanet.skyblock.planet.remote.event.player;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player from a remote planet tries to join a planet.
 * This event is used to handle player join actions on remote planets.
 */
public class RemotePlanetPlayerJoinEvent extends RemotePlanetPlayerEvent {

    public RemotePlanetPlayerJoinEvent(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId, playerId);
    }
}
