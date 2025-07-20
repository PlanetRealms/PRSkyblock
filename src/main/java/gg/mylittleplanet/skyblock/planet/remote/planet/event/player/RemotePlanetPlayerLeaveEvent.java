package gg.mylittleplanet.skyblock.planet.remote.planet.event.player;

import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player leaves the as a member of a planet which is loaded on a remote server.
 */
public class RemotePlanetPlayerLeaveEvent extends RemotePlanetPlayerEvent {

    public RemotePlanetPlayerLeaveEvent(@NotNull RemotePlanetData planetData, @NotNull UUID playerId) {
        super(planetData, playerId);
    }
}
