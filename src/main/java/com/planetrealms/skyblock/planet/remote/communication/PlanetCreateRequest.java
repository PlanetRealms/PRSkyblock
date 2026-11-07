package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.player.remote.communication.PlayerRequest;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * This forwards a planet creation with the RPC feature.
 * Expects a {@link RemotePlanetData} as a response.
 */
@Getter
@NotNullByDefault
public class PlanetCreateRequest extends PlayerRequest<RemotePlanetData> {
    private final String template;

    public PlanetCreateRequest(UUID playerId, String template) {
        super(playerId);
        this.template = template;
    }

    @Override
    public Type getResponseType() {
        return RemotePlanetData.class;
    }
}