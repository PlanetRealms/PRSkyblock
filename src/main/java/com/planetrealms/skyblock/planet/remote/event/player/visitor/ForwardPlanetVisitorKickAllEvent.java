package com.planetrealms.skyblock.planet.remote.event.player.visitor;

import com.planetrealms.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when all visitors are kicked from a remote planet.
 * This event is used to notify the system that all visitors have been kicked from a specific remote planet world.
 */
@Getter
public class ForwardPlanetVisitorKickAllEvent extends RemotePlanetPlayerEvent {

    public ForwardPlanetVisitorKickAllEvent(@NotNull UUID planetId,
                                           @NotNull UUID playerId) {
        super(planetId, playerId);
    }
}
