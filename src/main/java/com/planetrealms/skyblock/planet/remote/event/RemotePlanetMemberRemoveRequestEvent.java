package com.planetrealms.skyblock.planet.remote.event;

import com.planetrealms.skyblock.planet.remote.event.player.RemotePlanetPlayerRPCEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Removes a player from the planet hosted on another server.
 */
@Getter
public class RemotePlanetMemberRemoveRequestEvent extends RemotePlanetPlayerRPCEvent<Boolean> {

    public RemotePlanetMemberRemoveRequestEvent(@NotNull UUID planetId, @NotNull UUID playerId) {
        super(planetId, playerId);
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
