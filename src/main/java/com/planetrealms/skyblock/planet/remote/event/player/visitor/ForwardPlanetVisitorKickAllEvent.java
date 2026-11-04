package com.planetrealms.skyblock.planet.remote.event.player.visitor;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.event.player.ForwardPlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when all visitors are kicked from a remote planet.
 * This event is used to notify the system that all visitors have been kicked from a specific remote planet world.
 */
@Getter
public class ForwardPlanetVisitorKickAllEvent extends ForwardPlanetPlayerEvent<Boolean> {

    public ForwardPlanetVisitorKickAllEvent(@NotNull UUID planetId,
                                           @NotNull UUID playerId) {
        super(planetId, playerId);
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
