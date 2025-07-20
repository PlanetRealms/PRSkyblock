package gg.mylittleplanet.skyblock.planet.remote.planet.event.player;

import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player joins a remote planet.
 * This event is used to notify the remote server that a player wants to join a specific planet.
 */
public class RemotePlanetPlayerJoinEvent extends RemotePlanetPlayerEvent {

    public RemotePlanetPlayerJoinEvent(@NotNull RemotePlanetData planetData, @NotNull UUID playerId) {
        super(planetData, playerId);
    }
}
