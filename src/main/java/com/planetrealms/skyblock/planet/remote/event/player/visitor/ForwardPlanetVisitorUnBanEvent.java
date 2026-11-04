package com.planetrealms.skyblock.planet.remote.event.player.visitor;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.event.player.ForwardPlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a visitor is unbanned from visiting a remote planet.
 * This event is used to notify the system that a player has been unbanned from visiting a specific remote planet world.
 */
@Getter
public class ForwardPlanetVisitorUnBanEvent extends ForwardPlanetPlayerEvent<Boolean> {
    private final @NotNull UUID unbannedVisitorId;

    public ForwardPlanetVisitorUnBanEvent(@NotNull UUID planetId,
                                         @NotNull UUID playerId,
                                         @NotNull UUID unbannedVisitorId) {
        super(planetId, playerId);
        this.unbannedVisitorId = unbannedVisitorId;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
