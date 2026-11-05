package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.player.remote.communication.PlayerRPCRequest;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * This forwards a planet creation with the RPC feature.
 * Expects a {@link RemotePlanetData} as a response.
 */
@Getter
public class PlanetCreateRequest extends PlayerRPCRequest<RemotePlanetData> {
    private final @NotNull String template;

    public PlanetCreateRequest(@NotNull UUID playerId, @NotNull String template) {
        super(playerId);
        this.template = template;
    }

    @Override
    public @NotNull Type getResponseType() {
        return RemotePlanetData.class;
    }
}