package com.planetrealms.skyblock.planet.remote.event.player.visitor;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.event.player.ForwardPlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a visitor is banned from visiting a remote planet.
 * This event is used to notify the system that a player has been banned from visiting a specific remote planet world.
 */
@Getter
public class ForwardPlanetVisitorBanEvent extends ForwardPlanetPlayerEvent<Boolean> {
    private final @NotNull UUID bannedVisitorId;

    public ForwardPlanetVisitorBanEvent(@NotNull UUID planetId,
                                       @NotNull UUID playerId,
                                       @NotNull UUID bannedVisitorId) {
        super(planetId, playerId);
        this.bannedVisitorId = bannedVisitorId;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
