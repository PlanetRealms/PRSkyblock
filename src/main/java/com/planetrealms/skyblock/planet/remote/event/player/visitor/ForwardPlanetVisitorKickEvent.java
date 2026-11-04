package com.planetrealms.skyblock.planet.remote.event.player.visitor;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.event.player.ForwardPlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a visitor is kicked from a remote planet.
 * This event is used to notify the system that a player has been kicked from a specific remote planet world.
 */
@Getter
public class ForwardPlanetVisitorKickEvent extends ForwardPlanetPlayerEvent<Boolean> {
    private final @NotNull UUID kickedVisitorId;

    public ForwardPlanetVisitorKickEvent(@NotNull UUID planetId,
                                        @NotNull UUID playerId,
                                        @NotNull UUID kickedVisitorId) {
        super(planetId, playerId);
        this.kickedVisitorId = kickedVisitorId;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
