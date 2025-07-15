package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player joins a remote planet.
 * This event is used to notify the remote server that a player wants to warp to a specific planet.
 */
public class RemotePlanetPlayerWarpEvent extends RemotePlanetPlayerEvent {

    public RemotePlanetPlayerWarpEvent(@NotNull RemotePlanetData planetData, @NotNull UUID playerId) {
        super(planetData, playerId);
    }
}
