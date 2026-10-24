package com.planetrealms.skyblock.planet.remote.event.player.member;

import com.planetrealms.skyblock.planet.remote.event.player.ForwardPlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player leaves the as a member of a planet which is loaded on a remote server.
 */
@Getter
public class ForwardPlanetPlayerLeaveEvent extends ForwardPlanetPlayerEvent {

    public ForwardPlanetPlayerLeaveEvent(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId, playerId);
    }
}
