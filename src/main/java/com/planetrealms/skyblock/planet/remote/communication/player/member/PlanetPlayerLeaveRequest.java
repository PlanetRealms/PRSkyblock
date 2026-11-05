package com.planetrealms.skyblock.planet.remote.communication.player.member;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.communication.player.PlanetPlayerRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player leaves the as a member of a planet which is loaded on a remote server.
 */
@Getter
public class PlanetPlayerLeaveRequest extends PlanetPlayerRequest<Boolean> {

    public PlanetPlayerLeaveRequest(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId, playerId);
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
